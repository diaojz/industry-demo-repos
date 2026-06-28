package com.zykj.lis.service.impl;

import com.zykj.lis.domain.Specimen;
import com.zykj.lis.mapper.SpecimenMapper;
import com.zykj.lis.service.SpecimenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class SpecimenServiceImpl implements SpecimenService {

    @Autowired
    private SpecimenMapper specimenMapper;

    @Override
    public Long register(Specimen specimen) {
        specimen.setStatus("COLLECTED");
        if (specimen.getCollectedAt() == null) {
            specimen.setCollectedAt(LocalDateTime.now());
        }
        specimenMapper.insert(specimen);
        log.info("标本登记 barcode={}, 患者={}, 就诊号={}",
                specimen.getBarcode(), specimen.getPatientName(), specimen.getVisitNo());
        return specimen.getId();
    }

    @Override
    public void receive(String barcode) {
        specimenMapper.updateStatus(barcode, "RECEIVED");
    }

    @Override
    public void reject(String barcode, String reason) {
        // 不合格标本拒收，需重新采集
        specimenMapper.updateStatus(barcode, "REJECTED");
        log.info("标本拒收 barcode={}, 原因={}", barcode, reason);
    }

    @Override
    public Specimen getByBarcode(String barcode) {
        return specimenMapper.selectByBarcode(barcode);
    }

    @Override
    public List<Specimen> search(String keyword) {
        return specimenMapper.search(keyword);
    }
}
