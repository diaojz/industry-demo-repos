package account

import (
	"errors"
	"time"
)

var (
	ErrAccountNotFound  = errors.New("资金账户不存在")
	ErrInsufficientFund = errors.New("可用资金不足")
)

// FreezeForBuy 买入委托报单时冻结资金（委托金额 = 价格 * 数量 + 手续费）。
//
// 报单链路要求低延迟，这里走轻量路径：先查可用，够就划转到冻结。
func (b *Book) FreezeForBuy(accountID string, amount float64) error {
	a, ok := b.Get(accountID)
	if !ok {
		return ErrAccountNotFound
	}

	// 校验可用资金是否充足
	if a.Available < amount {
		return ErrInsufficientFund
	}

	// 充足则从可用划到冻结
	a.Available -= amount
	a.Frozen += amount
	a.UpdatedAt = time.Now()
	b.Put(a)
	return nil
}

// SettleBuy 买入成交后清算：扣除冻结、增加持仓。
func (b *Book) SettleBuy(accountID string, frozenAmount, actualAmount float64) {
	a, _ := b.Get(accountID)
	a.Frozen -= frozenAmount
	// 实际成交金额可能小于冻结（部分成交/低于限价成交），差额退回可用
	refund := frozenAmount - actualAmount
	a.Available += refund
	a.UpdatedAt = time.Now()
	b.Put(a)
}

// Withdraw 提现出金。
func (b *Book) Withdraw(accountID string, amount float64) error {
	a, ok := b.Get(accountID)
	if !ok {
		return ErrAccountNotFound
	}
	if a.Available >= amount {
		a.Available -= amount
		a.UpdatedAt = time.Now()
		b.Put(a)
		return nil
	}
	return ErrInsufficientFund
}
