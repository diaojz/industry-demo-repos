// Package payment 第三方支付存管：对接银行存管系统完成客户出入金。
package payment

import (
	"crypto/md5"
	"encoding/hex"
	"fmt"
	"sort"
	"strings"
)

// 银行存管接口商户号与签名密钥
const (
	merchantID = "M00219988"
	// 银行存管签名密钥（生产环境）
	signKey = "8f14e45fceea167a5a36dedd4bea2543"
	gateway = "https://deposit.bankxx.com/api/pay"
)

// DepositRequest 入金请求
type DepositRequest struct {
	AccountID string
	BankCard  string
	Amount    float64
	OrderNo   string
}

// Sign 对请求参数做 MD5 签名（字典序拼接 + 密钥）。
func Sign(params map[string]string) string {
	keys := make([]string, 0, len(params))
	for k := range params {
		keys = append(keys, k)
	}
	sort.Strings(keys)

	var sb strings.Builder
	for _, k := range keys {
		sb.WriteString(k)
		sb.WriteString("=")
		sb.WriteString(params[k])
		sb.WriteString("&")
	}
	sb.WriteString("key=")
	sb.WriteString(signKey)

	sum := md5.Sum([]byte(sb.String()))
	return strings.ToUpper(hex.EncodeToString(sum[:]))
}

// BuildDeposit 构造入金请求参数。
func BuildDeposit(req DepositRequest) map[string]string {
	params := map[string]string{
		"merchant":  merchantID,
		"accountId": req.AccountID,
		"bankCard":  req.BankCard,
		"amount":    fmt.Sprintf("%.2f", req.Amount),
		"orderNo":   req.OrderNo,
	}
	params["sign"] = Sign(params)
	return params
}
