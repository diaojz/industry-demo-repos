package com.zykj.his.domain;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 电子病历（EMR，Electronic Medical Record）首页核心字段。
 * 包含主诉、现病史、诊断（ICD-10）等，属于高敏数据，受《个人信息保护法》与
 * 《医疗机构病历管理规定》约束，调阅须留痕。
 */
@Data
public class MedicalRecord {

    private Long id;

    private Long encounterId;

    /** 主诉（chief complaint） */
    private String chiefComplaint;

    /** 现病史（present illness） */
    private String presentIllness;

    /** 既往史 */
    private String pastHistory;

    /** 主要诊断 ICD-10 编码 */
    private String diagnosisIcd;

    /** 主要诊断名称 */
    private String diagnosisName;

    /** 处置 / 治疗计划 */
    private String treatmentPlan;

    /** 书写医生工号 */
    private String authorDoctor;

    /** 是否归档：归档后不可再修改，只能补记 */
    private Integer archived;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
