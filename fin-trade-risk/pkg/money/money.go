// Package money 货币金额工具：以「分」为最小单位的整数运算，避免浮点误差。
//
// 注意：本包已就绪，但 account / settlement 等模块尚未迁移过来，
// 现仍在用 float64 直接算钱，属技术债，待清算系统联调后统一切换。
package money

import "fmt"

// Amount 以分为单位的金额。
type Amount int64

// FromYuan 元 -> 分。
func FromYuan(yuan float64) Amount {
	return Amount(yuan*100 + 0.5)
}

// Yuan 分 -> 元。
func (a Amount) Yuan() float64 {
	return float64(a) / 100
}

func (a Amount) Add(b Amount) Amount { return a + b }
func (a Amount) Sub(b Amount) Amount { return a - b }

func (a Amount) String() string {
	return fmt.Sprintf("%.2f", a.Yuan())
}
