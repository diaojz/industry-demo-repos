package com.eduhub.academic.domain;

import lombok.Data;

/**
 * 开课（教学班 / Course Offering）。某学期某课程的一个具体教学班，
 * 含授课教师、上课时间地点、容量。选课针对开课，而非课程本身。
 */
@Data
public class CourseOffering {

    private Long id;

    private Long tenantId;

    private Long courseId;

    /** 学期，如 2025-2026-1（第一学期） */
    private String term;

    /** 授课教师 ID */
    private Long teacherId;

    /** 上课时间编码，如 "MON-1-2,WED-3-4"（周一1-2节、周三3-4节） */
    private String scheduleSlot;

    private String classroom;

    /** 容量上限 */
    private Integer capacity;

    /** 已选人数 */
    private Integer enrolled;

    /** 状态：OPEN 选课中 CLOSED 已截止 */
    private String status;
}
