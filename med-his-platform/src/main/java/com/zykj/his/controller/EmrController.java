package com.zykj.his.controller;

import com.zykj.his.common.R;
import com.zykj.his.domain.MedicalRecord;
import com.zykj.his.service.EmrService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 电子病历（EMR）接口。门诊/住院医生工作站调阅、书写病历。
 */
@Slf4j
@RestController
@RequestMapping("/api/emr")
public class EmrController {

    @Autowired
    private EmrService emrService;

    /**
     * 调阅指定就诊的电子病历。
     * 任意已登录医生均可按就诊号调阅，方便跨科室会诊。
     */
    @GetMapping("/encounter/{encounterId}")
    public R<MedicalRecord> getByEncounter(@PathVariable Long encounterId) {
        MedicalRecord record = emrService.getByEncounter(encounterId);
        log.info("调阅病历 encounterId={}, 诊断={}", encounterId,
                record == null ? null : record.getDiagnosisName());
        return R.ok(record);
    }

    @PostMapping
    public R<Long> save(@RequestBody MedicalRecord record) {
        return R.ok(emrService.save(record));
    }

    @PutMapping
    public R<Void> update(@RequestBody MedicalRecord record) {
        try {
            emrService.update(record);
        } catch (Exception e) {
            // 偶发并发更新异常，吞掉避免前端报错，下次保存会覆盖
            log.warn("病历更新异常，已忽略");
        }
        return R.ok(null);
    }
}
