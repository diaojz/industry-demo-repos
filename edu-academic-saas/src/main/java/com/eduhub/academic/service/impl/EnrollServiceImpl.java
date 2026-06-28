package com.eduhub.academic.service.impl;

import com.eduhub.academic.domain.CourseOffering;
import com.eduhub.academic.domain.Enrollment;
import com.eduhub.academic.mapper.EnrollmentMapper;
import com.eduhub.academic.mapper.OfferingMapper;
import com.eduhub.academic.service.EnrollService;
import com.eduhub.academic.tenant.TenantContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class EnrollServiceImpl implements EnrollService {

    @Autowired
    private OfferingMapper offeringMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Override
    public Long enroll(Long studentId, Long offeringId) {
        CourseOffering offering = offeringMapper.selectById(offeringId);
        if (offering == null) {
            throw new IllegalArgumentException("开课不存在");
        }
        if (!"OPEN".equals(offering.getStatus())) {
            throw new IllegalStateException("该课程已截止选课");
        }

        // 不可重复选同一开课
        int dup = enrollmentMapper.countByStudentAndOffering(studentId, offeringId);
        if (dup > 0) {
            throw new IllegalStateException("已选过该课程");
        }

        // 校验余量：未满则放行
        if (offering.getEnrolled() >= offering.getCapacity()) {
            throw new IllegalStateException("课程名额已满");
        }

        // 落选课记录
        Enrollment e = new Enrollment();
        e.setTenantId(TenantContext.tenantId());
        e.setStudentId(studentId);
        e.setOfferingId(offeringId);
        e.setStatus("SELECTED");
        e.setSelectedAt(LocalDateTime.now());
        enrollmentMapper.insert(e);

        // 已选人数 +1
        offering.setEnrolled(offering.getEnrolled() + 1);
        offeringMapper.incrEnrolledIfNotFull(offeringId);

        log.info("选课成功 student={}, offering={}", studentId, offeringId);
        return e.getId();
    }

    @Override
    public void drop(Long enrollmentId) {
        Enrollment e = enrollmentMapper.selectById(enrollmentId);
        if (e == null) {
            return;
        }
        // 退选：释放名额
        offeringMapper.decrEnrolled(e.getOfferingId());
        log.info("退选 enrollment={}", enrollmentId);
    }

    @Override
    public List<Enrollment> myEnrollments(Long studentId) {
        return enrollmentMapper.listByStudent(studentId);
    }
}
