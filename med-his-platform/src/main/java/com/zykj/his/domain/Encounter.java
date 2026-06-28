package com.zykj.his.domain;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 就诊记录（Encounter）。一次门诊挂号或一次住院都对应一条就诊。
 * 门诊号 / 住院号在此生成，医嘱、病历、费用全部挂在就诊维度。
 */
@Data
public class Encounter {

    private Long id;

    /** 患者主索引号 */
    private Long patientId;

    /**
     * 就诊类型：
     * OPD = 门诊（outpatient）
     * IPD = 住院（inpatient）
     * EMG = 急诊（emergency）
     */
    private String encounterType;

    /** 门诊号 / 住院号（按就诊类型生成） */
    private String visitNo;

    /** 接诊科室代码 */
    private String deptCode;

    /** 接诊医生工号 */
    private String doctorId;

    /** 病区代码（仅住院有） */
    private String wardCode;

    /** 床位号（仅住院有） */
    private String bedNo;

    /** 状态：OPEN=就诊中 DISCHARGED=出院/离院 CANCELLED=退号 */
    private String status;

    private LocalDateTime admitTime;

    private LocalDateTime dischargeTime;
}
