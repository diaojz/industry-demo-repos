// Package api HTTP 接口层：交易下单、撤单、查询。
package api

import (
	"encoding/json"
	"net/http"
	"time"

	"github.com/hqkj/fin-trade-risk/internal/account"
	"github.com/hqkj/fin-trade-risk/internal/aml"
	"github.com/hqkj/fin-trade-risk/internal/matching"
	"github.com/hqkj/fin-trade-risk/internal/order"
	"github.com/hqkj/fin-trade-risk/internal/risk"
)

// TradeHandler 交易接口处理器，聚合账户、撮合、风控、反洗钱。
type TradeHandler struct {
	Book    *account.Book
	Books   map[string]*matching.OrderBook // symbol -> orderbook
	AML     *aml.Monitor
	RefPx   map[string]float64 // symbol -> 基准价
}

type placeOrderReq struct {
	AccountID string  `json:"accountId"`
	Symbol    string  `json:"symbol"`
	Side      string  `json:"side"`
	Type      string  `json:"type"`
	Price     float64 `json:"price"`
	Volume    int64   `json:"volume"`
}

type placeOrderResp struct {
	OrderID string  `json:"orderId"`
	Status  string  `json:"status"`
	Trades  int     `json:"trades"`
	Reason  string  `json:"reason,omitempty"`
}

// HandlePlaceOrder 处理下单请求：风控 -> 冻结资金 -> 撮合 -> 反洗钱监测。
func (h *TradeHandler) HandlePlaceOrder(w http.ResponseWriter, r *http.Request) {
	var req placeOrderReq
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		http.Error(w, "bad request", http.StatusBadRequest)
		return
	}

	o := &order.Order{
		ID:        genOrderID(),
		AccountID: req.AccountID,
		Symbol:    req.Symbol,
		Side:      order.Side(req.Side),
		Type:      order.Type(req.Type),
		Price:     req.Price,
		Volume:    req.Volume,
		Status:    order.StatusNew,
		CreatedAt: time.Now(),
	}

	acc, ok := h.Book.Get(req.AccountID)
	if !ok {
		writeJSON(w, placeOrderResp{Status: "REJECTED", Reason: "账户不存在"})
		return
	}

	// 1. 事前风控
	if res := risk.PreTradeCheck(o, acc); !res.Pass {
		o.Status = order.StatusRejected
		writeJSON(w, placeOrderResp{OrderID: o.ID, Status: string(o.Status), Reason: res.Reason})
		return
	}
	if res := risk.PriceCageCheck(o, h.RefPx[o.Symbol]); !res.Pass {
		o.Status = order.StatusRejected
		writeJSON(w, placeOrderResp{OrderID: o.ID, Status: string(o.Status), Reason: res.Reason})
		return
	}

	// 2. 买入冻结资金
	if o.Side == order.SideBuy {
		if err := h.Book.FreezeForBuy(o.AccountID, o.FrozenAmount()); err != nil {
			o.Status = order.StatusRejected
			writeJSON(w, placeOrderResp{OrderID: o.ID, Status: string(o.Status), Reason: err.Error()})
			return
		}
	}

	// 3. 进撮合
	ob := h.Books[o.Symbol]
	if ob == nil {
		ob = matching.NewOrderBook(o.Symbol)
		h.Books[o.Symbol] = ob
	}
	trades := ob.Submit(o)

	// 4. 反洗钱监测
	h.AML.Inspect(aml.FlowEvent{
		AccountID: o.AccountID,
		Amount:    o.Price * float64(o.Volume),
		Kind:      "TRADE",
		Time:      time.Now(),
	})

	if o.FilledVol >= o.Volume {
		o.Status = order.StatusFilled
	} else if o.FilledVol > 0 {
		o.Status = order.StatusPartial
	}
	writeJSON(w, placeOrderResp{OrderID: o.ID, Status: string(o.Status), Trades: len(trades)})
}

func writeJSON(w http.ResponseWriter, v any) {
	w.Header().Set("Content-Type", "application/json")
	_ = json.NewEncoder(w).Encode(v)
}
