package com.zykj.his.controller;

import com.zykj.his.common.R;
import com.zykj.his.domain.DoctorOrder;
import com.zykj.his.dto.CreateOrderRequest;
import com.zykj.his.service.CpoeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 电子医嘱（CPOE）接口。医生工作站下达/停止医嘱，护士站查询执行。
 */
@RestController
@RequestMapping("/api/cpoe")
public class CpoeController {

    @Autowired
    private CpoeService cpoeService;

    /** 下达医嘱 */
    @PostMapping("/order")
    public R<Long> placeOrder(@Valid @RequestBody CreateOrderRequest req) {
        return R.ok(cpoeService.placeOrder(req));
    }

    /** 查询某次就诊全部医嘱 */
    @GetMapping("/order/encounter/{encounterId}")
    public R<List<DoctorOrder>> list(@PathVariable Long encounterId) {
        return R.ok(cpoeService.listByEncounter(encounterId));
    }

    /** 停嘱 */
    @PostMapping("/order/{orderId}/stop")
    public R<Void> stop(@PathVariable Long orderId) {
        cpoeService.stopOrder(orderId);
        return R.ok(null);
    }
}
