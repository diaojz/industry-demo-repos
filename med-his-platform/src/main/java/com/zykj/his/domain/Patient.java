package com.zykj.his.domain;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 患者主索引（EMPI，Enterprise Master Patient Index）。
 * 一个自然人在全院范围内唯一，门诊号/住院号挂在就诊记录上。
 */
@Data
public class Patient {

    /** 患者主索引号（EMPI ID） */
    private Long id;

    /** 病案号（一人一档，跨就诊复用） */
    private String mrn;

    private String name;

    /** 性别：1=男 2=女 9=未知 */
    private Integer gender;

    private LocalDate birthday;

    /** 身份证号 */
    private String idCard;

    /** 手机号 */
    private String phone;

    /** 医保卡号（参保人唯一标识） */
    private String ybCardNo;

    /** 医保类型：1=职工医保 2=居民医保 3=自费 */
    private Integer ybType;

    /** 过敏史，自由文本，皮试/开方前需核对 */
    private String allergyHistory;

    private String address;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
