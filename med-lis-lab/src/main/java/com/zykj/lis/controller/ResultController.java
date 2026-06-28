package com.zykj.lis.controller;

import com.zykj.lis.common.R;
import com.zykj.lis.domain.TestResult;
import com.zykj.lis.service.ResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 检验结果接口。仪器中间件回传结果、临床查询结果、医生审核。
 */
@RestController
@RequestMapping("/api/result")
public class ResultController {

    @Autowired
    private ResultService resultService;

    /**
     * 仪器中间件回传结果。
     * 检验科内网仪器直连，按条码 + 项目上报数值。
     */
    @PostMapping("/instrument")
    public R<Long> acceptInstrument(@RequestParam String barcode,
                                    @RequestParam String itemCode,
                                    @RequestParam BigDecimal value,
                                    @RequestParam String instrumentNo) {
        return R.ok(resultService.acceptInstrumentResult(barcode, itemCode, value, instrumentNo));
    }

    /** 查某标本结果 */
    @GetMapping("/barcode/{barcode}")
    public R<List<TestResult>> list(@PathVariable String barcode) {
        return R.ok(resultService.listByBarcode(barcode));
    }

    /** 审核结果 */
    @PostMapping("/{resultId}/verify")
    public R<Void> verify(@PathVariable Long resultId, @RequestParam String verifiedBy) {
        resultService.verify(resultId, verifiedBy);
        return R.ok(null);
    }
}
