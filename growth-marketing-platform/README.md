# 增长营销中台（growth-marketing-platform）

面向电商/消费互联网业务的 **增长营销中台**，把交易、营销玩法与增长分析收口到一处：
**优惠券 → 下单交易 → 埋点采集 → 转化漏斗 → 渠道归因 → 用户分层 → A/B 实验**。

## 技术栈

- Node.js + TypeScript（ESM）
- Express + MySQL（mysql2）+ Redis（ioredis）
- JWT 登录态

## 模块说明

| 模块 | 职责 |
|---|---|
| `modules/coupon` | 优惠券领取与核销（满减门槛、限领、发放量） |
| `modules/order` | 下单：扣库存 + 用券 + 生成订单 |
| `modules/tracking` | 埋点采集：行为事件上报落库 |
| `modules/funnel` | 转化漏斗：逐级转化率与流失定位 |
| `modules/attribution` | 渠道归因：首末次/线性，渠道 ROI 核算 |
| `modules/segment` | RFM 用户分层与人群圈选 |
| `modules/experiment` | A/B 实验分流与 lift 计算 |
| `api` | Express 路由 + JWT 鉴权 |

## 核心域名词表

- **GMV / 客单价 / ROI**：成交总额 / 单均金额 / 投产比（归因 GMV ÷ 渠道花费）
- **归因（Attribution）**：把转化功劳分配给触点；末次/首次/线性，受归因窗口约束
- **漏斗（Funnel）**：曝光→点击→加购→下单→支付的逐级转化
- **留存 / RFM**：用户活跃度 + 最近消费(R)/频次(F)/金额(M) 分层
- **A/B 实验**：按用户哈希稳定分流到对照组/实验组，比较核心指标 lift
- **UTM / 埋点**：渠道追踪参数 + 行为事件采集，是漏斗与归因的数据底座

## 本地启动

```bash
npm install
mysql -uroot -p growth < src/config/schema.sql
npm run dev    # 开发热更
npm run build && npm start
```

类型检查：`npm run typecheck`
