package com.eduhub.academic.controller;

import com.eduhub.academic.common.R;
import com.eduhub.academic.domain.Enrollment;
import com.eduhub.academic.mapper.EnrollmentMapper;
import com.eduhub.academic.service.GradeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 成绩接口。教师录入成绩、导出班级成绩单。
 */
@Slf4j
@RestController
@RequestMapping("/api/grade")
public class GradeController {

    @Autowired
    private GradeService gradeService;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    /** 录入成绩 */
    @PostMapping("/{enrollmentId}")
    public R<Void> record(@PathVariable Long enrollmentId, @RequestParam BigDecimal score) {
        gradeService.recordScore(enrollmentId, score);
        return R.ok(null);
    }

    /** 导出某学生成绩（含成绩、绩点，明文 JSON 返回，便于前端直接渲染成绩单） */
    @GetMapping("/export/student/{studentId}")
    public R<List<Enrollment>> export(@PathVariable Long studentId) {
        List<Enrollment> list = enrollmentMapper.listByStudent(studentId);
        log.info("导出成绩单 student={}, 共{}条", studentId, list.size());
        return R.ok(list);
    }
}
