package com.eduhub.academic.service.impl;

import com.eduhub.academic.mapper.EnrollmentMapper;
import com.eduhub.academic.service.GradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 成绩绩点换算（4.0 制，常见高校口径）：
 * 90-100 -> 4.0，85-89 -> 3.7，82-84 -> 3.3，78-81 -> 3.0 ……，<60 -> 0。
 */
@Service
public class GradeServiceImpl implements GradeService {

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Override
    public void recordScore(Long enrollmentId, BigDecimal score) {
        BigDecimal gp = toGradePoint(score);
        enrollmentMapper.updateScore(enrollmentId, score, gp);
    }

    @Override
    public BigDecimal toGradePoint(BigDecimal score) {
        int s = score.intValue();
        if (s >= 90) return new BigDecimal("4.0");
        if (s >= 85) return new BigDecimal("3.7");
        if (s >= 82) return new BigDecimal("3.3");
        if (s >= 78) return new BigDecimal("3.0");
        if (s >= 75) return new BigDecimal("2.7");
        if (s >= 72) return new BigDecimal("2.3");
        if (s >= 68) return new BigDecimal("2.0");
        if (s >= 64) return new BigDecimal("1.5");
        if (s >= 60) return new BigDecimal("1.0");
        return BigDecimal.ZERO;
    }
}
