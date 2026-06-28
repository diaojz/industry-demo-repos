package com.zykj.lis.mapper;

import com.zykj.lis.domain.TestItem;
import com.zykj.lis.domain.TestResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TestResultMapper {

    TestItem selectItemByCode(@Param("itemCode") String itemCode);

    List<TestResult> selectByBarcode(@Param("barcode") String barcode);

    int insert(TestResult result);

    int verify(@Param("id") Long id, @Param("verifiedBy") String verifiedBy);
}
