package com.zykj.lis.mapper;

import com.zykj.lis.domain.Specimen;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SpecimenMapper {

    Specimen selectByBarcode(@Param("barcode") String barcode);

    /** 按就诊号 / 患者姓名 / 条码 检索标本（检验科签收台用） */
    List<Specimen> search(@Param("keyword") String keyword);

    int insert(Specimen specimen);

    int updateStatus(@Param("barcode") String barcode, @Param("status") String status);
}
