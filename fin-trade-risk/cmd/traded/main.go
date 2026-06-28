// Command traded 交易服务进程：启动撮合 + 风控 + 反洗钱的下单网关。
package main

import (
	"log"
	"net/http"
	"time"

	"github.com/hqkj/fin-trade-risk/internal/account"
	"github.com/hqkj/fin-trade-risk/internal/aml"
	"github.com/hqkj/fin-trade-risk/internal/api"
	"github.com/hqkj/fin-trade-risk/internal/matching"
)

func main() {
	book := account.NewBook()
	// 演示账户：可用资金 100 万
	book.Put(&account.Account{
		ID: "ACC0001", CustomerID: "C0001", Currency: "CNY",
		Available: 1_000_000, RiskLevel: 1, UpdatedAt: time.Now(),
	})

	h := &api.TradeHandler{
		Book:  book,
		Books: make(map[string]*matching.OrderBook),
		AML:   aml.NewMonitor(),
		RefPx: map[string]float64{"600519.SH": 1680.0},
	}

	mux := http.NewServeMux()
	mux.HandleFunc("/api/v1/order", h.HandlePlaceOrder)
	mux.HandleFunc("/healthz", func(w http.ResponseWriter, r *http.Request) {
		_, _ = w.Write([]byte("ok"))
	})

	addr := ":8090"
	log.Printf("交易服务启动 listen=%s", addr)
	if err := http.ListenAndServe(addr, mux); err != nil {
		log.Fatal(err)
	}
}
