-- 云教务 SaaS 建表脚本（多租户同库共表，按 tenant_id 隔离）

CREATE TABLE edu_course (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    tenant_id   BIGINT      NOT NULL COMMENT '租户(学校/机构)ID',
    course_code VARCHAR(32) NOT NULL COMMENT '课程代码 租户内唯一',
    course_name VARCHAR(128) NOT NULL,
    credit      DECIMAL(4,1) COMMENT '学分',
    hours       INT COMMENT '总课时',
    department  VARCHAR(64) COMMENT '开课院系',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tenant_code (tenant_id, course_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程';

CREATE TABLE edu_offering (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id     BIGINT NOT NULL,
    course_id     BIGINT NOT NULL,
    term          VARCHAR(16) COMMENT '学期 如2025-2026-1',
    teacher_id    BIGINT,
    schedule_slot VARCHAR(128) COMMENT '上课时间 如 MON-1-2,WED-3-4',
    classroom     VARCHAR(32),
    capacity      INT COMMENT '容量上限',
    enrolled      INT DEFAULT 0 COMMENT '已选人数',
    status        VARCHAR(16) DEFAULT 'OPEN' COMMENT 'OPEN/CLOSED',
    PRIMARY KEY (id),
    KEY idx_tenant_term (tenant_id, term)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='开课(教学班)';

CREATE TABLE edu_enrollment (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id   BIGINT NOT NULL,
    student_id  BIGINT NOT NULL,
    offering_id BIGINT NOT NULL,
    status      VARCHAR(16) DEFAULT 'SELECTED' COMMENT 'SELECTED/DROPPED/GRADED',
    score       DECIMAL(5,2) COMMENT '百分制成绩',
    grade_point DECIMAL(3,1) COMMENT '绩点',
    selected_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_student (tenant_id, student_id),
    KEY idx_offering (offering_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课记录';
