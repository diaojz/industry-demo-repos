# 行业示例代码库集（industry-demo-repos）

一组**跨行业、可编译/可运行**的工程示例项目，用于「扫盘 Review / 行业画像」能力的演示与回归。
每个子目录是一个独立可构建的项目，覆盖不同行业、不同技术栈，并**刻意保留行业行话与真实可被指出的问题**，方便演示「扫代码 → 反推行业 → 用行话讲问题 → 打分给改法」。

> ⚠️ 各项目配置中的密钥 / 口令 / 凭证均为**演示用编造值**，非真实凭据。

## 项目一览

| 项目 | 行业 | 技术栈 | 业务范围 |
|---|---|---|---|
| [`med-his-platform`](./med-his-platform) | 医疗 | Java / Spring Boot | HIS：门诊/住院/医嘱 CPOE/电子病历 EMR/医保结算 |
| [`med-lis-lab`](./med-lis-lab) | 医疗 | Java / Spring Boot | LIS：标本/上机/结果判读/危急值/质控（与 HIS 同行业不同子域） |
| [`fin-trade-risk`](./fin-trade-risk) | 金融 | Go | 证券交易：委托/撮合/风控/反洗钱 AML/T+1 清算 |
| [`growth-marketing-platform`](./growth-marketing-platform) | 消费互联网 | TypeScript / Node | 增长营销中台：优惠券/下单/埋点/漏斗/归因/RFM/A-B 实验 |
| [`vehicle-aftersales-iot`](./vehicle-aftersales-iot) | 汽车 / 物流 | Python | 车联网售后：TBOX 遥测/OBD 故障码诊断/质保判定/工单闭环 |
| [`edu-academic-saas`](./edu-academic-saas) | 教育 / SaaS | Java / Spring Boot | 在线教务：课程/选课/排课冲突/成绩 GPA（多租户） |

## 技术栈分布（按实测源码行数）

- Java ~1950 行（45%）· Go ~794 行（18%）· TypeScript ~636 行（15%）· Python ~465 行（11%）
- 合计 6 项目 · ~4.8k 行源码 · 136 文件

## 各项目如何构建 / 运行

| 项目 | 命令 |
|---|---|
| `med-his-platform` / `med-lis-lab` / `edu-academic-saas` | `mvn -o compile`（需 JDK 8，见下方说明） |
| `fin-trade-risk` | `go build ./...` |
| `growth-marketing-platform` | `npm run typecheck`（或 `npm install && npm run dev`） |
| `vehicle-aftersales-iot` | `cd src && python -m vasiot.demo`（纯标准库可直接跑） |

### Spring Boot 项目编译说明

- 三个 Java 项目用 JDK 8 编译（本机默认 JDK 17 会触发 Lombok `TypeTag::UNKNOWN`）：
  ```bash
  export JAVA_HOME="/Library/Java/JavaVirtualMachines/temurin-8.jdk/Contents/Home"
  ```
- pom 已配置 `maven-compiler-plugin` 的 Lombok `annotationProcessorPaths`，否则 `@Data/@Slf4j` 不生成。

## 行业行话与埋点（演示讲点）

每个项目都内置该行业的专有名词与真实可扫问题，例如：

- **医疗**：医保起付线/甲乙类/封顶线、医嘱皮试核对、危急值 panic value 上报；埋点：隐私明文、SQL 注入、金额用浮点、越权调阅病历、危急值漏报
- **金融**：T+1 交收、价格笼子、反洗钱 STR；埋点：钱用 float64、并发扣款无锁、签名密钥明文
- **消费互联网**：GMV/ROI/归因/漏斗/RFM；埋点：领券超发、下单超卖、PII 明文日志
- **汽车/物流**：VIN/OBD-II/DTC/三电/SOC/质保；埋点：VIN 拼 SQL、遥测无鉴权、异常吞掉丢帧
- **教育/SaaS**：租户隔离/选课冲突/GPA；埋点：多租户越权、选课非原子超容
