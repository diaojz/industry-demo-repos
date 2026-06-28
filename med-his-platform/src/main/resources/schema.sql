-- 智云康健 HIS 平台 建表脚本
-- 字符集 utf8mb4，引擎 InnoDB

-- 患者主索引（EMPI）
CREATE TABLE pat_patient (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '患者主索引号',
    mrn             VARCHAR(32)  NOT NULL COMMENT '病案号',
    name            VARCHAR(64)  NOT NULL COMMENT '姓名',
    gender          TINYINT      DEFAULT 9 COMMENT '性别 1男2女9未知',
    birthday        DATE         COMMENT '出生日期',
    id_card         VARCHAR(32)  COMMENT '身份证号（明文存储）',
    phone           VARCHAR(20)  COMMENT '手机号',
    yb_card_no      VARCHAR(32)  COMMENT '医保卡号',
    yb_type         TINYINT      COMMENT '医保类型 1职工2居民3自费',
    allergy_history VARCHAR(512) COMMENT '过敏史',
    address         VARCHAR(256) COMMENT '住址',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_mrn (mrn),
    KEY idx_idcard (id_card)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者主索引';

-- 就诊记录
CREATE TABLE enc_encounter (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    patient_id     BIGINT      NOT NULL COMMENT '患者主索引号',
    encounter_type VARCHAR(8)  NOT NULL COMMENT 'OPD门诊 IPD住院 EMG急诊',
    visit_no       VARCHAR(32) NOT NULL COMMENT '门诊号/住院号',
    dept_code      VARCHAR(16) COMMENT '接诊科室',
    doctor_id      VARCHAR(16) COMMENT '接诊医生工号',
    ward_code      VARCHAR(16) COMMENT '病区',
    bed_no         VARCHAR(16) COMMENT '床位号',
    status         VARCHAR(16) DEFAULT 'OPEN' COMMENT 'OPEN/DISCHARGED/CANCELLED',
    admit_time     DATETIME,
    discharge_time DATETIME,
    PRIMARY KEY (id),
    UNIQUE KEY uk_visit_no (visit_no),
    KEY idx_patient (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='就诊记录';

-- 电子病历（EMR）
CREATE TABLE emr_record (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    encounter_id    BIGINT       NOT NULL COMMENT '就诊ID',
    chief_complaint VARCHAR(512) COMMENT '主诉',
    present_illness TEXT         COMMENT '现病史',
    past_history    TEXT         COMMENT '既往史',
    diagnosis_icd   VARCHAR(32)  COMMENT '主要诊断ICD-10',
    diagnosis_name  VARCHAR(128) COMMENT '主要诊断名称',
    treatment_plan  TEXT         COMMENT '治疗计划',
    author_doctor   VARCHAR(16)  COMMENT '书写医生工号',
    archived        TINYINT      DEFAULT 0 COMMENT '是否归档',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_encounter (encounter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电子病历';

-- 电子医嘱（CPOE）
CREATE TABLE cpoe_order (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    encounter_id    BIGINT        NOT NULL,
    order_category  VARCHAR(8)    COMMENT 'DRUG/LAB/EXAM/NURS',
    order_nature    VARCHAR(8)    COMMENT 'LONG长嘱 TEMP临嘱',
    item_code       VARCHAR(32)   COMMENT '项目编码',
    item_name       VARCHAR(128)  COMMENT '项目名称',
    dosage          DECIMAL(10,3) COMMENT '剂量',
    dosage_unit     VARCHAR(16),
    route           VARCHAR(16)   COMMENT '给药途径',
    frequency       VARCHAR(16)   COMMENT '频次',
    skin_test_flag  TINYINT       DEFAULT 0 COMMENT '是否需皮试',
    ordering_doctor VARCHAR(16),
    status          VARCHAR(16)   DEFAULT 'NEW',
    order_time      DATETIME      DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_encounter (encounter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电子医嘱';
