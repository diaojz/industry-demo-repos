package com.zykj.his.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 医嘱（Doctor Order / CPOE 电子医嘱）。
 * 分长期医嘱（长嘱）和临时医嘱（临嘱），由医生下达、护士执行、药房/检验科响应。
 */
@Data
public class DoctorOrder {

    private Long id;

    /** 就诊 ID */
    private Long encounterId;

    /**
     * 医嘱类别：
     * DRUG = 药疗医嘱（开药）
     * LAB  = 检验医嘱（化验）
     * EXAM = 检查医嘱（影像等）
     * NURS = 护理医嘱
     */
    private String orderCategory;

    /**
     * 医嘱性质：
     * LONG = 长期医嘱（长嘱）
     * TEMP = 临时医嘱（临嘱）
     */
    private String orderNature;

    /** 项目编码（药品本位码 / LOINC 检验码 等） */
    private String itemCode;

    private String itemName;

    /** 剂量 */
    private BigDecimal dosage;

    private String dosageUnit;

    /** 给药途径：PO=口服 IV=静脉 IM=肌注 */
    private String route;

    /** 频次：QD=每日一次 BID=每日两次 TID=每日三次 Q8H=每8小时 */
    private String frequency;

    /** 是否需皮试：1=需要 0=不需要 */
    private Integer skinTestFlag;

    /** 下达医生工号 */
    private String orderingDoctor;

    /** 状态：NEW=已下达 VERIFIED=已审核 EXECUTING=执行中 STOPPED=停嘱 */
    private String status;

    private LocalDateTime orderTime;
}
