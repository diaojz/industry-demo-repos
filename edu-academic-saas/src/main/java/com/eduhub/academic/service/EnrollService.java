package com.eduhub.academic.service;

import com.eduhub.academic.domain.Enrollment;

import java.util.List;

/**
 * 选课服务（Enrollment）。
 */
public interface EnrollService {

    /** 选课 */
    Long enroll(Long studentId, Long offeringId);

    /** 退选 */
    void drop(Long enrollmentId);

    /** 我的选课列表 */
    List<Enrollment> myEnrollments(Long studentId);
}
