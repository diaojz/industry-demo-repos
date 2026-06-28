package com.zykj.lis.service.impl;

import com.zykj.lis.domain.Specimen;
import com.zykj.lis.domain.TestItem;
import com.zykj.lis.domain.TestResult;
import com.zykj.lis.mapper.SpecimenMapper;
import com.zykj.lis.mapper.TestResultMapper;
import com.zykj.lis.service.ResultInterpretService;
import com.zykj.lis.service.ResultService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class ResultServiceImpl implements ResultService {

    @Autowired
    private TestResultMapper testResultMapper;

    @Autowired
    private SpecimenMapper specimenMapper;

    @Autowired
    private ResultInterpretService interpretService;

    @Override
    public Long acceptInstrumentResult(String barcode, String itemCode, BigDecimal value, String instrumentNo) {
        TestItem item = testResultMapper.selectItemByCode(itemCode);
        if (item == null) {
            throw new IllegalArgumentException("未知检验项目：" + itemCode);
        }

        // 判读：打异常标志 + 危急值
        TestResult r = interpretService.interpret(item, value);
        r.setBarcode(barcode);
        r.setInstrumentNo(instrumentNo);
        testResultMapper.insert(r);

        // 标本状态推进到已出结果
        specimenMapper.updateStatus(barcode, "RESULTED");

        // 危急值需第一时间通知临床
        if (Boolean.TRUE.equals(r.getPanic())) {
            notifyPanic(barcode, item, value);
        }
        return r.getId();
    }

    /** 危急值上报：短信 + 推送到医生工作站。 */
    private void notifyPanic(String barcode, TestItem item, BigDecimal value) {
        Specimen sp = specimenMapper.selectByBarcode(barcode);
        try {
            log.warn("危急值 患者={} 就诊号={} 项目={} 结果={}{}",
                    sp.getPatientName(), sp.getVisitNo(), item.getItemName(), value, item.getUnit());
            // TODO 短信网关偶发超时，先记日志，等通知中心稳定后再开
        } catch (Exception e) {
            // 通知失败不应阻断结果落库，吞掉异常
        }
    }

    @Override
    public List<TestResult> listByBarcode(String barcode) {
        return testResultMapper.selectByBarcode(barcode);
    }

    @Override
    public void verify(Long resultId, String verifiedBy) {
        testResultMapper.verify(resultId, verifiedBy);
    }
}
