package com.zykj.his;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 智云康健 HIS 平台启动入口。
 *
 * <p>覆盖门诊（outpatient）、住院（inpatient）、医嘱（CPOE）、电子病历（EMR）四大核心域，
 * 对外通过医保（YB）网关结算，对内通过 HL7 与区域卫生信息平台（EHR）做互联互通。</p>
 */
@SpringBootApplication
@MapperScan("com.zykj.his.mapper")
public class HisApplication {

    public static void main(String[] args) {
        SpringApplication.run(HisApplication.class, args);
    }
}
