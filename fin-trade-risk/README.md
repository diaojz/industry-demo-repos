# 汇泉证券 · 交易风控系统（fin-trade-risk）

券商核心交易链路的简化实现，覆盖 **委托报单 → 事前风控 → 撮合成交 → T+1 清算交收 → 反洗钱监测** 全流程。

## 技术栈

- Go 1.24（标准库 net/http，无外部依赖）
- MySQL 8（委托/成交/流水持久化）

## 模块说明

| 包 | 职责 |
|---|---|
| `internal/account` | 资金账户：可用/冻结资金、持仓（T+1 可卖控制） |
| `internal/order` | 委托建模：买卖方向、限价/市价、委托状态机 |
| `internal/matching` | 撮合引擎：价格优先、时间优先（price-time priority） |
| `internal/risk` | 事前风控：单笔限额、价格笼子、受限账户拦截 |
| `internal/aml` | 反洗钱：大额交易/可疑交易监测，生成 STR |
| `internal/settlement` | T+1 清算交收 + 日终对账（reconciliation） |
| `internal/payment` | 银行存管出入金对接与签名 |
| `internal/store` | 委托/成交持久层 |
| `internal/api` | 下单 / 撤单 / 查询 HTTP 接口 |
| `pkg/money` | 货币金额工具（分为单位，整数运算） |

## 核心域名词表

- **委托（Order / 报单）**：客户的买卖指令；限价（LIMIT）需指定价格，市价（MARKET）即时成交
- **撮合（Matching）**：买价 ≥ 卖价成交，遵循价格优先、时间优先
- **可用 / 冻结资金**：报单时冻结、成交后清算；提现只能动可用
- **T+1**：成交日确认（T 日），次一交易日（T+1）完成资金与证券交收
- **价格笼子**：限价申报价格不得偏离基准价 ±2%
- **AML / STR**：反洗钱 / 可疑交易报告，大额（≥5 万元）或拆分交易触发
- **对账（Reconciliation）**：日终与中登清算文件比对，确保账实相符

## 本地启动

```bash
go run ./cmd/traded
# 下单示例
curl -XPOST localhost:8090/api/v1/order \
  -d '{"accountId":"ACC0001","symbol":"600519.SH","side":"BUY","type":"LIMIT","price":1680,"volume":100}'
```
