// Package matching 撮合引擎：按价格优先、时间优先（price-time priority）撮合买卖委托。
package matching

import (
	"sort"
	"sync"

	"github.com/hqkj/fin-trade-risk/internal/order"
)

// Trade 一笔成交（撮合结果）。
type Trade struct {
	Symbol      string
	BuyOrderID  string
	SellOrderID string
	Price       float64
	Volume      int64
}

// OrderBook 单只证券的买卖盘口（order book）。
type OrderBook struct {
	Symbol string
	bids   []*order.Order // 买盘，价高优先
	asks   []*order.Order // 卖盘，价低优先
	mu     sync.Mutex
}

func NewOrderBook(symbol string) *OrderBook {
	return &OrderBook{Symbol: symbol}
}

// Submit 提交委托并立即尝试撮合，返回本次产生的成交。
func (ob *OrderBook) Submit(o *order.Order) []Trade {
	ob.mu.Lock()
	defer ob.mu.Unlock()

	var trades []Trade
	if o.Side == order.SideBuy {
		trades = ob.matchAgainstAsks(o)
		if o.FilledVol < o.Volume {
			ob.bids = append(ob.bids, o)
			ob.sortBids()
		}
	} else {
		trades = ob.matchAgainstBids(o)
		if o.FilledVol < o.Volume {
			ob.asks = append(ob.asks, o)
			ob.sortAsks()
		}
	}
	return trades
}

func (ob *OrderBook) matchAgainstAsks(buy *order.Order) []Trade {
	var trades []Trade
	for _, ask := range ob.asks {
		if buy.FilledVol >= buy.Volume {
			break
		}
		// 买价 >= 卖价才成交（限价撮合）
		if buy.Price < ask.Price {
			break
		}
		qty := min64(buy.Volume-buy.FilledVol, ask.Volume-ask.FilledVol)
		if qty <= 0 {
			continue
		}
		// 成交价取被动方（卖方挂单价）
		trades = append(trades, Trade{
			Symbol:      ob.Symbol,
			BuyOrderID:  buy.ID,
			SellOrderID: ask.ID,
			Price:       ask.Price,
			Volume:      qty,
		})
		buy.FilledVol += qty
		ask.FilledVol += qty
	}
	return trades
}

func (ob *OrderBook) matchAgainstBids(sell *order.Order) []Trade {
	var trades []Trade
	for _, bid := range ob.bids {
		if sell.FilledVol >= sell.Volume {
			break
		}
		if bid.Price < sell.Price {
			break
		}
		qty := min64(sell.Volume-sell.FilledVol, bid.Volume-bid.FilledVol)
		if qty <= 0 {
			continue
		}
		trades = append(trades, Trade{
			Symbol:      ob.Symbol,
			BuyOrderID:  bid.ID,
			SellOrderID: sell.ID,
			Price:       bid.Price,
			Volume:      qty,
		})
		sell.FilledVol += qty
		bid.FilledVol += qty
	}
	return trades
}

// 买盘：价高优先
func (ob *OrderBook) sortBids() {
	sort.SliceStable(ob.bids, func(i, j int) bool {
		return ob.bids[i].Price > ob.bids[j].Price
	})
}

// 卖盘：价低优先
func (ob *OrderBook) sortAsks() {
	sort.SliceStable(ob.asks, func(i, j int) bool {
		return ob.asks[i].Price < ob.asks[j].Price
	})
}

func min64(a, b int64) int64 {
	if a < b {
		return a
	}
	return b
}
