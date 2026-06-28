package com.zykj.lis.service.impl;

import com.zykj.lis.domain.TestItem;
import com.zykj.lis.domain.TestResult;
import com.zykj.lis.service.ResultInterpretService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 结果判读：
 *   value < panicLow  -> LL（危急低）
 *   value > panicHigh -> HH（危急高）
 *   value < refLow    -> L（偏低）
 *   value > refHigh   -> H（偏高）
 *   否则               -> N（正常）
 */
@Service
public class ResultInterpretServiceImpl implements ResultInterpretService {

    @Override
    public TestResult interpret(TestItem item, BigDecimal value) {
        TestResult r = new TestResult();
        r.setItemCode(item.getItemCode());
        r.setResultValue(value);

        String flag = "N";
        boolean panic = false;

        if (item.getPanicLow() != null && value.compareTo(item.getPanicLow()) < 0) {
            flag = "LL";
            panic = true;
        } else if (item.getPanicHigh() != null && value.compareTo(item.getPanicHigh()) > 0) {
            flag = "HH";
            panic = true;
        } else if (item.getRefLow() != null && value.compareTo(item.getRefLow()) < 0) {
            flag = "L";
        } else if (item.getRefHigh() != null && value.compareTo(item.getRefHigh()) > 0) {
            flag = "H";
        }

        r.setAbnormalFlag(flag);
        r.setPanic(panic);
        return r;
    }
}
