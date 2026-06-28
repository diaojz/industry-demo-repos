package com.zykj.his.mapper;

import com.zykj.his.domain.DoctorOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DoctorOrderMapper {

    List<DoctorOrder> selectByEncounterId(@Param("encounterId") Long encounterId);

    int insert(DoctorOrder order);

    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
