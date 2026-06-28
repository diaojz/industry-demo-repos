package com.zykj.lis.domain;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 标本/样本（Specimen）。检验流程的物理载体，以条码（barcode）唯一标识，
 * 关联 HIS 就诊号与患者。状态机驱动检验全流程。
 */
@Data
public class Specimen {

    private Long id;

    /** 标本条码，全院唯一，贴管即生成 */
    private String barcode;

    /** 关联 HIS 就诊号 */
    private String visitNo;

    /** 患者姓名（冗余，便于核对） */
    private String patientName;

    /** 标本类型：BLD 全血 SER 血清 URN 尿液 CSF 脑脊液 */
    private String specimenType;

    /**
     * 状态：
     * COLLECTED 已采集
     * RECEIVED  已签收（进入检验科）
     * ON_MACHINE 上机检测中
     * RESULTED  已出结果
     * VERIFIED  已审核
     * REJECTED  已拒收（溶血/凝块/量不足）
     */
    private String status;

    /** 采集时间（TAT 周转时间起算点） */
    private LocalDateTime collectedAt;

    /** 签收时间 */
    private LocalDateTime receivedAt;
}
