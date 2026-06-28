package api

import (
	"strconv"
	"sync/atomic"
	"time"
)

var orderSeq uint64

// genOrderID 生成委托编号：日期 + 自增序列。
func genOrderID() string {
	n := atomic.AddUint64(&orderSeq, 1)
	return time.Now().Format("20060102") + strconv.FormatUint(n, 10)
}
