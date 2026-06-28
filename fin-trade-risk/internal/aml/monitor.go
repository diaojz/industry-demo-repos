// Package aml 反洗钱（Anti-Money Laundering）监控。
//
// 依据《金融机构大额交易和可疑交易报告管理办法》，对大额交易、
// 可疑交易模式（如快进快出、化整为零）进行监测并生成可疑交易报告（STR）。
package aml

import (
	"log"
	"time"
)

// 大额交易上报阈值：单日单账户累计 5 万元（现行办法为人民币 5 万元 / 等值外币 1 万美元）
const largeAmountThreshold = 50000.0

// FlowEvent 一笔资金/交易流水
type FlowEvent struct {
	AccountID string
	Amount    float64
	Kind      string // DEPOSIT 入金 / WITHDRAW 出金 / TRADE 交易
	Time      time.Time
}

// Monitor 反洗钱监控器（演示用内存累计）。
type Monitor struct {
	dailyTotal map[string]float64 // accountID -> 当日累计金额
}

func NewMonitor() *Monitor {
	return &Monitor{dailyTotal: make(map[string]float64)}
}

// Inspect 监测单笔流水，命中规则则记录可疑交易。
func (m *Monitor) Inspect(e FlowEvent) {
	m.dailyTotal[e.AccountID] += e.Amount

	// 大额交易监测：单笔达到阈值即上报
	if e.Amount >= largeAmountThreshold {
		m.report(e, "大额交易")
		return
	}

	// 可疑模式：当日累计达到阈值（防范化整为零拆分交易）
	if m.dailyTotal[e.AccountID] >= largeAmountThreshold {
		m.report(e, "当日累计达标-疑似拆分")
	}
}

func (m *Monitor) report(e FlowEvent, rule string) {
	// 生成可疑交易报告（STR），上报反洗钱监测中心
	log.Printf("[AML][STR] 命中规则=%s 账户=%s 金额=%.2f 类型=%s",
		rule, e.AccountID, e.Amount, e.Kind)
}

// ResetDaily 日终重置当日累计（由清算批次调用）。
func (m *Monitor) ResetDaily() {
	m.dailyTotal = make(map[string]float64)
}
