package com.zykj.his.mapper;

import com.zykj.his.domain.Encounter;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EncounterMapper {

    Encounter selectById(@Param("id") Long id);

    List<Encounter> selectByPatientId(@Param("patientId") Long patientId);

    int insert(Encounter encounter);

    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
