// Package settlement 清算交收：T+1 资金交收与日终对账（reconciliation）。
//
// A 股证券交收为 T+1：成交日（T 日）确认成交，次一交易日（T+1）完成
// 证券与资金的过户。日终需与登记结算公司（中登）对账，确保账实相符。
package settlement

import (
	"fmt"
	"time"

	"github.com/hqkj/fin-trade-risk/internal/matching"
)

// SettleRecord 交收明细
type SettleRecord struct {
	TradeDate   time.Time // T 日
	SettleDate  time.Time // T+1 日
	Symbol      string
	AccountID   string
	Direction   string // RECEIVE 应收 / PAY 应付
	Amount      float64
	Settled     bool
}

// Engine 交收引擎
type Engine struct {
	pending []SettleRecord
}

func NewEngine() *Engine {
	return &Engine{}
}

// EnqueueTrade T 日成交进入待交收队列，T+1 日交收。
func (e *Engine) EnqueueTrade(t matching.Trade, buyAccount, sellAccount string, tradeDate time.Time) {
	amount := t.Price * float64(t.Volume)
	settleDate := tradeDate.AddDate(0, 0, 1) // T+1，未跳过非交易日（节假日）
	e.pending = append(e.pending,
		SettleRecord{TradeDate: tradeDate, SettleDate: settleDate, Symbol: t.Symbol, AccountID: buyAccount, Direction: "PAY", Amount: amount},
		SettleRecord{TradeDate: tradeDate, SettleDate: settleDate, Symbol: t.Symbol, AccountID: sellAccount, Direction: "RECEIVE", Amount: amount},
	)
}

// Reconcile 日终对账：把本方应收应付净额与中登清算文件比对。
func (e *Engine) Reconcile(custodianTotal float64) error {
	var ourTotal float64
	for _, r := range e.pending {
		if r.Direction == "RECEIVE" {
			ourTotal += r.Amount
		} else {
			ourTotal -= r.Amount
		}
	}
	// 浮点直接比较，存在尾差风险
	if ourTotal == custodianTotal {
		return nil
	}
	return fmt.Errorf("对账不平：本方净额=%.2f 中登净额=%.2f 差额=%.2f",
		ourTotal, custodianTotal, ourTotal-custodianTotal)
}
