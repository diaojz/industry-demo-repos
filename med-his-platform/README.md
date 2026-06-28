# 智云康健 HIS 平台（his-platform）

面向二级以上医院的 **医院信息系统（HIS）** 核心服务，覆盖门诊（OPD）、住院（IPD）、
电子医嘱（CPOE）、电子病历（EMR）四大核心域，对外通过医保（YB）网关结算，
对内通过 HL7 与区域卫生信息平台（EHR）做互联互通。

## 技术栈

- Java 8 + Spring Boot 2.7
- MyBatis + MySQL 8
- Lombok

## 模块说明

| 包 | 职责 |
|---|---|
| `controller` | 门诊医生工作站 / 护士站 / 建卡台 对接的 REST 接口 |
| `service` | 业务编排：建档、医嘱下达（CPOE）、病历书写（EMR）、医保结算 |
| `mapper` | MyBatis 持久层 |
| `domain` | 领域模型：患者（EMPI）、就诊（Encounter）、医嘱、病历 |

## 核心域名词表

- **EMPI**：患者主索引，一人一档，跨就诊复用病案号（MRN）
- **Encounter**：就诊，一次挂号或一次住院；门诊号/住院号在此生成
- **CPOE**：电子医嘱，分长嘱（LONG）/临嘱（TEMP），药疗医嘱需核对皮试与过敏史
- **EMR**：电子病历，含主诉、现病史、诊断（ICD-10）；归档后不可修改
- **YB**：医保，住院结算涉及起付线、甲乙类目录、报销比例、封顶线

## 本地启动

```bash
# 1. 建库建表
mysql -uroot -p his < src/main/resources/schema.sql
# 2. 启动
mvn spring-boot:run
```

服务地址：`http://localhost:8080/his`
