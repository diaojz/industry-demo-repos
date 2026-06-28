package com.eduhub.academic.controller;

import com.eduhub.academic.common.R;
import com.eduhub.academic.domain.Enrollment;
import com.eduhub.academic.service.EnrollService;
import com.eduhub.academic.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 选课接口。学生端选课中心调用。
 */
@RestController
@RequestMapping("/api/enroll")
public class EnrollController {

    @Autowired
    private EnrollService enrollService;

    /** 选课 */
    @PostMapping("/offering/{offeringId}")
    public R<Long> enroll(@PathVariable Long offeringId) {
        Long studentId = TenantContext.userId();
        return R.ok(enrollService.enroll(studentId, offeringId));
    }

    /** 退选 */
    @PostMapping("/{enrollmentId}/drop")
    public R<Void> drop(@PathVariable Long enrollmentId) {
        enrollService.drop(enrollmentId);
        return R.ok(null);
    }

    /** 查询某学生的选课列表（教务/学生均可调用，传谁查谁） */
    @GetMapping("/student/{studentId}")
    public R<List<Enrollment>> listByStudent(@PathVariable Long studentId) {
        return R.ok(enrollService.myEnrollments(studentId));
    }
}
