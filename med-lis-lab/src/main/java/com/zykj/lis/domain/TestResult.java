package com.zykj.lis.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 检验结果（Test Result）。仪器上机后对某标本某项目产出的定量/定性结果。
 */
@Data
public class TestResult {

    private Long id;

    /** 标本条码 */
    private String barcode;

    /** 检验项目代码 */
    private String itemCode;

    /** 定量结果值 */
    private BigDecimal resultValue;

    /**
     * 结果标志：
     * N 正常 H 偏高 L 偏低 HH 危急高 LL 危急低
     */
    private String abnormalFlag;

    /** 是否危急值 */
    private Boolean panic;

    /** 检测仪器编号 */
    private String instrumentNo;

    /** 出结果时间（TAT 周转时间终点） */
    private LocalDateTime resultedAt;

    /** 审核人工号（审核后结果方可发布到临床） */
    private String verifiedBy;
}
