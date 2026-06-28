package com.zykj.his.service;

import com.zykj.his.domain.MedicalRecord;

public interface EmrService {

    /** 按就诊调阅电子病历 */
    MedicalRecord getByEncounter(Long encounterId);

    /** 书写/暂存病历 */
    Long save(MedicalRecord record);

    /** 修改病历（归档后不可改） */
    void update(MedicalRecord record);
}
