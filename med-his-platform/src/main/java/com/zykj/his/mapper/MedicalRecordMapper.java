package com.zykj.his.mapper;

import com.zykj.his.domain.MedicalRecord;
import org.apache.ibatis.annotations.Param;

public interface MedicalRecordMapper {

    MedicalRecord selectByEncounterId(@Param("encounterId") Long encounterId);

    int insert(MedicalRecord record);

    int updateById(MedicalRecord record);
}
