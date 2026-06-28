package com.eduhub.academic.service;

import java.math.BigDecimal;

/**
 * 成绩与绩点（GPA）服务。
 */
public interface GradeService {

    /** 录入百分制成绩，自动换算绩点并出分 */
    void recordScore(Long enrollmentId, BigDecimal score);

    /** 百分制 -> 绩点（4.0 制）换算 */
    BigDecimal toGradePoint(BigDecimal score);
}
