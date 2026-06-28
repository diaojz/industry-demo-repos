// Package order 委托域：客户买卖委托（报单）的建模与生命周期。
package order

import "time"

// Side 买卖方向
type Side string

const (
	SideBuy  Side = "BUY"  // 买入
	SideSell Side = "SELL" // 卖出
)

// Type 委托类型
type Type string

const (
	TypeLimit  Type = "LIMIT"  // 限价委托
	TypeMarket Type = "MARKET" // 市价委托
)

// Status 委托状态
type Status string

const (
	StatusNew      Status = "NEW"      // 已报
	StatusPartial  Status = "PARTIAL"  // 部分成交
	StatusFilled   Status = "FILLED"   // 全部成交
	StatusCanceled Status = "CANCELED" // 已撤
	StatusRejected Status = "REJECTED" // 废单（风控/资金不足）
)

// Order 委托单（报单）。
type Order struct {
	ID         string
	AccountID  string
	Symbol     string // 证券代码
	Side       Side
	Type       Type
	Price      float64 // 限价；市价单为 0
	Volume     int64   // 委托数量（股），必须为 100 的整数倍（一手）
	FilledVol  int64   // 已成交数量
	Status     Status
	RejectCode string // 废单原因码
	CreatedAt  time.Time
}

// Frozen 计算该买入委托需冻结的资金（含 0.025% 佣金，最低 5 元）。
func (o *Order) FrozenAmount() float64 {
	notional := o.Price * float64(o.Volume)
	fee := notional * 0.00025
	if fee < 5 {
		fee = 5
	}
	return notional + fee
}
