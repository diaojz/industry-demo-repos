package com.zykj.his.mapper;

import com.zykj.his.domain.Patient;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PatientMapper {

    Patient selectById(@Param("id") Long id);

    /** 按身份证 / 病案号 / 姓名 模糊检索（建卡台、分诊台用） */
    List<Patient> searchByKeyword(@Param("keyword") String keyword);

    int insert(Patient patient);

    int updateById(Patient patient);
}
