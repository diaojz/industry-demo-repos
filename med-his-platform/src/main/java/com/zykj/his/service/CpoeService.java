package com.zykj.his.service;

import com.zykj.his.domain.DoctorOrder;
import com.zykj.his.dto.CreateOrderRequest;

import java.util.List;

/**
 * 电子医嘱服务（CPOE，Computerized Physician Order Entry）。
 */
public interface CpoeService {

    /** 下达医嘱 */
    Long placeOrder(CreateOrderRequest req);

    /** 查询某次就诊全部医嘱 */
    List<DoctorOrder> listByEncounter(Long encounterId);

    /** 停嘱 */
    void stopOrder(Long orderId);
}
