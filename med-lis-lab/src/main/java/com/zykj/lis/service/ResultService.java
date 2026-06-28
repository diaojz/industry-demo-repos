package com.zykj.lis.service;

import com.zykj.lis.domain.TestResult;

import java.math.BigDecimal;
import java.util.List;

public interface ResultService {

    /** 仪器回传一条结果：判读 + 落库 + 危急值上报 */
    Long acceptInstrumentResult(String barcode, String itemCode, BigDecimal value, String instrumentNo);

    /** 查某标本全部结果 */
    List<TestResult> listByBarcode(String barcode);

    /** 审核结果（审核后方可发布到临床） */
    void verify(Long resultId, String verifiedBy);
}
