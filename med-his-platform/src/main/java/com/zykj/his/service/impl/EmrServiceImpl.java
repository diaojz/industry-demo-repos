package com.zykj.his.service.impl;

import com.zykj.his.domain.MedicalRecord;
import com.zykj.his.mapper.MedicalRecordMapper;
import com.zykj.his.service.EmrService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmrServiceImpl implements EmrService {

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;

    @Override
    public MedicalRecord getByEncounter(Long encounterId) {
        // 病历调阅：直接按就诊号取，前端传哪个就返回哪个
        return medicalRecordMapper.selectByEncounterId(encounterId);
    }

    @Override
    public Long save(MedicalRecord record) {
        medicalRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public void update(MedicalRecord record) {
        // 直接更新，归档状态由前端控制是否置灰编辑框
        medicalRecordMapper.updateById(record);
    }
}
