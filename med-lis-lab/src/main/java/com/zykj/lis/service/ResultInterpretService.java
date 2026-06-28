package com.zykj.lis.service;

import com.zykj.lis.domain.TestItem;
import com.zykj.lis.domain.TestResult;

import java.math.BigDecimal;

/**
 * 结果判读服务：根据参考区间与危急值阈值，给结果打异常标志、判危急值。
 */
public interface ResultInterpretService {

    /**
     * 判读单个结果值。
     *
     * @param item  检验项目（含参考区间与危急值阈值）
     * @param value 仪器结果值
     * @return 填好 abnormalFlag 与 panic 的结果对象
     */
    TestResult interpret(TestItem item, BigDecimal value);
}
