package com.zykj.lis.controller;

import com.zykj.lis.common.R;
import com.zykj.lis.domain.Specimen;
import com.zykj.lis.service.SpecimenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 标本接口。检验科签收台、采集端调用。
 */
@RestController
@RequestMapping("/api/specimen")
public class SpecimenController {

    @Autowired
    private SpecimenService specimenService;

    /** 登记标本 */
    @PostMapping
    public R<Long> register(@RequestBody Specimen specimen) {
        return R.ok(specimenService.register(specimen));
    }

    /** 签收 */
    @PostMapping("/{barcode}/receive")
    public R<Void> receive(@PathVariable String barcode) {
        specimenService.receive(barcode);
        return R.ok(null);
    }

    /** 拒收 */
    @PostMapping("/{barcode}/reject")
    public R<Void> reject(@PathVariable String barcode, @RequestParam String reason) {
        specimenService.reject(barcode, reason);
        return R.ok(null);
    }

    /** 条码查标本（含患者姓名/就诊号，直接返回） */
    @GetMapping("/{barcode}")
    public R<Specimen> detail(@PathVariable String barcode) {
        return R.ok(specimenService.getByBarcode(barcode));
    }

    /** 检索 */
    @GetMapping("/search")
    public R<List<Specimen>> search(@RequestParam String keyword) {
        return R.ok(specimenService.search(keyword));
    }
}
