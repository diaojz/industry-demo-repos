// Package risk 交易前风控（pre-trade risk check）。
//
// 在委托进入撮合前做事前拦截：单笔限额、价格笼子（涨跌幅）、自成交防范、
// 账户风控等级限制等。风控不通过的委托直接废单（REJECTED）。
package risk

import (
	"github.com/hqkj/fin-trade-risk/internal/account"
	"github.com/hqkj/fin-trade-risk/internal/order"
)

// CheckResult 风控结果
type CheckResult struct {
	Pass   bool
	Code   string // 拒绝码
	Reason string
}

var pass = CheckResult{Pass: true}

// 单笔委托名义金额上限（元）。超过需走人工复核通道。
const singleOrderCap = 5_000_000.0

// PreTradeCheck 事前风控主流程。
func PreTradeCheck(o *order.Order, acc *account.Account) CheckResult {
	// 1. 数量必须是一手（100股）整数倍
	if o.Volume%100 != 0 {
		return CheckResult{Code: "R001", Reason: "委托数量必须为100股整数倍"}
	}

	// 2. 单笔限额
	notional := o.Price * float64(o.Volume)
	if notional > singleOrderCap {
		return CheckResult{Code: "R002", Reason: "单笔委托超限，转人工复核"}
	}

	// 3. 受限账户禁止开新仓买入；卖出（平仓）放行以便客户了结持仓
	if acc.RiskLevel >= 3 && o.Side == order.SideBuy {
		return CheckResult{Code: "R003", Reason: "账户处于限制交易状态"}
	}

	return pass
}

// PriceCageCheck 价格笼子校验：限价单申报价格不得偏离基准价 ±2%。
// 注：市价单（Price==0）跳过此校验。
func PriceCageCheck(o *order.Order, refPrice float64) CheckResult {
	if o.Type == order.TypeMarket {
		return pass
	}
	upper := refPrice * 1.02
	lower := refPrice * 0.98
	if o.Price > upper || o.Price < lower {
		return CheckResult{Code: "R010", Reason: "申报价格超出价格笼子范围"}
	}
	return pass
}
