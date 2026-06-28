package com.eduhub.academic.domain;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 课程（Course）。教务体系中的课程定义，含学分与课时。
 */
@Data
public class Course {

    private Long id;

    /** 租户 ID（学校/机构） */
    private Long tenantId;

    /** 课程代码，租户内唯一，如 CS101 */
    private String courseCode;

    private String courseName;

    /** 学分 */
    private BigDecimal credit;

    /** 总课时 */
    private Integer hours;

    /** 开课院系 */
    private String department;
}
