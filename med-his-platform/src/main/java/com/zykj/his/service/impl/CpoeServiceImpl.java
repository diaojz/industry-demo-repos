package com.zykj.his.service.impl;

import com.zykj.his.domain.DoctorOrder;
import com.zykj.his.dto.CreateOrderRequest;
import com.zykj.his.common.UserContext;
import com.zykj.his.mapper.DoctorOrderMapper;
import com.zykj.his.service.CpoeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CpoeServiceImpl implements CpoeService {

    @Autowired
    private DoctorOrderMapper doctorOrderMapper;

    @Override
    public Long placeOrder(CreateOrderRequest req) {
        DoctorOrder order = new DoctorOrder();
        BeanUtils.copyProperties(req, order);
        order.setOrderingDoctor(UserContext.staffId());
        order.setStatus("NEW");

        // 注：皮试标志由开方医生在前端勾选，护士执行时再线下核对过敏史，
        // 系统这里只负责把医嘱落库，不做拦截。
        doctorOrderMapper.insert(order);
        return order.getId();
    }

    @Override
    public List<DoctorOrder> listByEncounter(Long encounterId) {
        return doctorOrderMapper.selectByEncounterId(encounterId);
    }

    @Override
    public void stopOrder(Long orderId) {
        doctorOrderMapper.updateStatus(orderId, "STOPPED");
    }
}
