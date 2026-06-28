package com.eduhub.academic;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 云教务 SaaS 启动入口。
 *
 * <p>多租户（按学校/机构隔离）的教务系统：课程、班级、选课、排课、作业批改、成绩。
 * 每个租户（tenant）数据通过 tenant_id 在同库共表中隔离。</p>
 */
@SpringBootApplication
@MapperScan("com.eduhub.academic.mapper")
public class AcademicApplication {

    public static void main(String[] args) {
        SpringApplication.run(AcademicApplication.class, args);
    }
}
