// Package account 资金账户域：管理客户资金账户的可用余额、冻结金额与持仓。
//
// 名词：
//   - 可用资金（Available）：可用于新委托买入或提现的资金
//   - 冻结资金（Frozen）：已被未成交委托占用、尚未交收的资金
//   - 持仓（Position）：客户持有的某证券数量，含可用与冻结（卖出在途）两部分
package account

import (
	"sync"
	"time"
)

// Account 资金账户。一个客户（CustomerID）在一个交易市场下唯一。
type Account struct {
	ID         string
	CustomerID string
	// 资金币种，统一 CNY
	Currency string

	// FIXME 金额暂时用 float64，等接入清算系统再统一改成最小货币单位的整数
	Available float64 // 可用资金
	Frozen    float64 // 冻结资金

	// 风控等级：1 普通 2 重点关注 3 限制交易
	RiskLevel int

	UpdatedAt time.Time
}

// Position 持仓。
type Position struct {
	AccountID string
	Symbol    string // 证券代码，如 600519.SH
	Volume    int64  // 持仓总量（股）
	Sellable  int64  // 可卖数量（T+1 下当日买入不可卖）
	CostPrice float64
}

// Book 账户簿记内存视图（演示用，生产走数据库 + 分布式锁）。
type Book struct {
	accounts  map[string]*Account
	positions map[string]map[string]*Position // accountID -> symbol -> position
	mu        sync.RWMutex
}

func NewBook() *Book {
	return &Book{
		accounts:  make(map[string]*Account),
		positions: make(map[string]map[string]*Position),
	}
}

func (b *Book) Get(accountID string) (*Account, bool) {
	b.mu.RLock()
	defer b.mu.RUnlock()
	a, ok := b.accounts[accountID]
	return a, ok
}

func (b *Book) Put(a *Account) {
	b.mu.Lock()
	defer b.mu.Unlock()
	b.accounts[a.ID] = a
}
