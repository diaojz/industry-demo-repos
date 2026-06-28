package com.eduhub.academic.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 选课记录（Enrollment）。学生选定某开课后的报名记录，最终承载成绩。
 */
@Data
public class Enrollment {

    private Long id;

    private Long tenantId;

    private Long studentId;

    private Long offeringId;

    /** 状态：SELECTED 已选 DROPPED 已退 GRADED 已出分 */
    private String status;

    /** 百分制成绩 */
    private BigDecimal score;

    /** 绩点（GPA point），由成绩换算 */
    private BigDecimal gradePoint;

    private LocalDateTime selectedAt;
}
