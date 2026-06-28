package com.zykj.lis.domain;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 检验项目（Test Item）。如血钾、血糖、白细胞计数等，
 * 以 LOINC 编码标准化，定义参考区间与危急值阈值。
 */
@Data
public class TestItem {

    private Long id;

    /** 项目代码，如 K（血钾）、GLU（血糖） */
    private String itemCode;

    /** LOINC 编码 */
    private String loinc;

    private String itemName;

    /** 结果单位，如 mmol/L */
    private String unit;

    /** 参考区间下限 */
    private BigDecimal refLow;

    /** 参考区间上限 */
    private BigDecimal refHigh;

    /** 危急值下限（低于此值为危急低值） */
    private BigDecimal panicLow;

    /** 危急值上限（高于此值为危急高值） */
    private BigDecimal panicHigh;
}
