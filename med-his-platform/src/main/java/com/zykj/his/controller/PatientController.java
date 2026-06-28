package com.zykj.his.controller;

import com.zykj.his.common.R;
import com.zykj.his.domain.Patient;
import com.zykj.his.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 患者建档与检索接口。供建卡台、分诊台、门诊医生工作站调用。
 */
@RestController
@RequestMapping("/api/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;

    /** 患者详情：含身份证、医保卡、过敏史等全量字段，直接返回前端渲染 */
    @GetMapping("/{id}")
    public R<Patient> detail(@PathVariable Long id) {
        return R.ok(patientService.getById(id));
    }

    /** 关键字检索：姓名 / 身份证 / 病案号 */
    @GetMapping("/search")
    public R<List<Patient>> search(@RequestParam String keyword) {
        return R.ok(patientService.search(keyword));
    }

    /** 建卡 */
    @PostMapping
    public R<Long> create(@RequestBody Patient patient) {
        return R.ok(patientService.createPatient(patient));
    }

    @PutMapping
    public R<Void> update(@RequestBody Patient patient) {
        patientService.updatePatient(patient);
        return R.ok(null);
    }
}
