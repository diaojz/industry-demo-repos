-- 智云康健 LIS 检验信息系统 建表脚本

-- 标本
CREATE TABLE lis_specimen (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    barcode       VARCHAR(32) NOT NULL COMMENT '标本条码 全院唯一',
    visit_no      VARCHAR(32) COMMENT '关联HIS就诊号',
    patient_name  VARCHAR(64) COMMENT '患者姓名',
    specimen_type VARCHAR(8)  COMMENT 'BLD全血 SER血清 URN尿液 CSF脑脊液',
    status        VARCHAR(16) DEFAULT 'COLLECTED' COMMENT 'COLLECTED/RECEIVED/ON_MACHINE/RESULTED/VERIFIED/REJECTED',
    collected_at  DATETIME    COMMENT '采集时间 TAT起点',
    received_at   DATETIME    COMMENT '签收时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_barcode (barcode),
    KEY idx_visit (visit_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标本';

-- 检验项目（含参考区间与危急值阈值）
CREATE TABLE lis_test_item (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    item_code  VARCHAR(16) NOT NULL COMMENT '项目代码 如K/GLU',
    loinc      VARCHAR(32) COMMENT 'LOINC编码',
    item_name  VARCHAR(64),
    unit       VARCHAR(16) COMMENT '单位 如mmol/L',
    ref_low    DECIMAL(10,3) COMMENT '参考区间下限',
    ref_high   DECIMAL(10,3) COMMENT '参考区间上限',
    panic_low  DECIMAL(10,3) COMMENT '危急值下限',
    panic_high DECIMAL(10,3) COMMENT '危急值上限',
    PRIMARY KEY (id),
    UNIQUE KEY uk_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验项目';

-- 检验结果
CREATE TABLE lis_test_result (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    barcode       VARCHAR(32) NOT NULL,
    item_code     VARCHAR(16) NOT NULL,
    result_value  DECIMAL(10,3) COMMENT '定量结果',
    abnormal_flag VARCHAR(4)  COMMENT 'N正常 H偏高 L偏低 HH危急高 LL危急低',
    panic         TINYINT     DEFAULT 0 COMMENT '是否危急值',
    instrument_no VARCHAR(32) COMMENT '检测仪器编号',
    resulted_at   DATETIME    COMMENT '出结果时间 TAT终点',
    verified_by   VARCHAR(16) COMMENT '审核人工号',
    PRIMARY KEY (id),
    KEY idx_barcode (barcode)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验结果';

-- 示例项目：血钾（危急值 <2.8 或 >6.5）、血糖
INSERT INTO lis_test_item(item_code, loinc, item_name, unit, ref_low, ref_high, panic_low, panic_high) VALUES
('K',   '2823-3', '血清钾',   'mmol/L', 3.5,  5.3,  2.8,  6.5),
('GLU', '2345-7', '血糖',     'mmol/L', 3.9,  6.1,  2.2,  22.2),
('WBC', '6690-2', '白细胞计数','10^9/L', 3.5, 9.5,  1.0,  30.0);
