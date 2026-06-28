package com.zykj.lis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 智云康健 LIS（检验信息系统）启动入口。
 *
 * <p>覆盖检验科全流程：标本采集签收（specimen）→ 上机检测 → 结果审核 →
 * 危急值（critical value）报告 → 室内质控（QC）。与 HIS 通过就诊号联动，
 * 仪器通过 ASTM/HL7 双向对接自动回传结果。</p>
 */
@SpringBootApplication
@MapperScan("com.zykj.lis.mapper")
public class LisApplication {

    public static void main(String[] args) {
        SpringApplication.run(LisApplication.class, args);
    }
}
