# 云教务 SaaS（academic-saas）

面向学校/培训机构的 **多租户在线教务系统**：课程、开课（教学班）、选课、排课冲突检测、
成绩与绩点（GPA）。一套服务支撑多个租户，数据按 `tenant_id` 隔离。

## 技术栈

- Java 8 + Spring Boot 2.7
- MyBatis + MySQL 8
- 多租户：同库共表 + tenant_id 行级隔离

## 模块说明

| 包 | 职责 |
|---|---|
| `controller` | 选课中心 / 成绩录入导出 REST 接口 |
| `service` | 选课、成绩绩点换算、排课冲突检测 |
| `mapper` | 开课/选课持久层 |
| `domain` | 课程 Course / 开课 CourseOffering / 选课 Enrollment |
| `tenant` | 多租户上下文与拦截器 |

## 核心域名词表

- **租户（Tenant）**：一所学校/一家机构；SaaS 同库共表，靠 tenant_id 隔离
- **课程 / 开课**：课程是定义（含学分），开课是「某学期某课程的教学班」；选课针对开课
- **学期（Term）**：如 2025-2026-1
- **选课冲突**：两个开课的上课时段（MON-1-2 这类）有交集则不可同时选
- **学分 / GPA**：百分制成绩按 4.0 制换算绩点，加权得 GPA
- **容量 / 名额**：开课 capacity 与 enrolled，选课不可超容

## 本地启动

```bash
mysql -uroot -p academic < src/main/resources/schema.sql
mvn spring-boot:run
```
