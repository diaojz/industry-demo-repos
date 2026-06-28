# 智云康健 LIS 检验信息系统（lis-lab）

医院 **检验科信息系统（LIS）**，覆盖标本全流程：采集登记 → 签收 → 上机检测 →
结果判读 → 危急值报告 → 审核发布。与 HIS 通过就诊号联动，仪器经 ASTM/HL7 双向对接自动回传结果。

> 与 `med-his-platform`（HIS 门诊住院医嘱病历）同属医疗行业、同一技术栈，但属不同子域：
> HIS 管「诊疗」，LIS 管「检验」。可用于验证同行业跨系统的扫描复用。

## 技术栈

- Java 8 + Spring Boot 2.7
- MyBatis + MySQL 8
- Lombok

## 模块说明

| 包 | 职责 |
|---|---|
| `controller` | 签收台 / 仪器中间件 / 临床查询 接口 |
| `service` | 标本签收拒收、结果判读、危急值上报、结果审核 |
| `mapper` | 标本 / 检验项目 / 结果 持久层 |
| `domain` | 标本 Specimen / 检验项目 TestItem / 结果 TestResult |

## 核心域名词表

- **标本（Specimen）**：检验的物理载体，以条码（barcode）唯一标识，关联就诊号
- **检验项目（TestItem）**：以 LOINC 标准化，定义参考区间与危急值阈值
- **参考区间**：正常值范围（refLow ~ refHigh），超出标 H/L
- **危急值（Panic / Critical Value）**：危及生命的极端值（如血钾 <2.8 或 >6.5），须第一时间通知临床
- **室内质控（QC）**：每日上机前用质控品验证仪器准确度
- **TAT（Turnaround Time）**：标本周转时间，从采集到出结果的时长
- **双向 LIS**：仪器通过 ASTM/HL7 自动回传结果，无需手工录入

## 本地启动

```bash
mysql -uroot -p lis < src/main/resources/schema.sql
mvn spring-boot:run
```

服务地址：`http://localhost:8081/lis`
