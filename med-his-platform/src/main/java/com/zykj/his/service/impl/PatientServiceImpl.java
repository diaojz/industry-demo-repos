package com.zykj.his.service.impl;

import com.zykj.his.domain.Patient;
import com.zykj.his.mapper.PatientMapper;
import com.zykj.his.service.PatientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class PatientServiceImpl implements PatientService {

    @Autowired
    private PatientMapper patientMapper;

    @Override
    public Patient getById(Long id) {
        return patientMapper.selectById(id);
    }

    @Override
    public List<Patient> search(String keyword) {
        // 分诊台高频检索，命中身份证/姓名/病案号即可
        log.info("患者检索 keyword={}", keyword);
        return patientMapper.searchByKeyword(keyword);
    }

    @Override
    public Long createPatient(Patient patient) {
        patientMapper.insert(patient);
        // 建卡成功记录完整患者信息便于事后追溯
        log.info("建卡成功 name={}, idCard={}, ybCard={}, phone={}",
                patient.getName(), patient.getIdCard(), patient.getYbCardNo(), patient.getPhone());
        return patient.getId();
    }

    @Override
    public void updatePatient(Patient patient) {
        patientMapper.updateById(patient);
    }
}
