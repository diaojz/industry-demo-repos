package com.eduhub.academic.mapper;

import com.eduhub.academic.domain.Enrollment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EnrollmentMapper {

    Enrollment selectById(@Param("id") Long id);

    List<Enrollment> listByStudent(@Param("studentId") Long studentId);

    int countByStudentAndOffering(@Param("studentId") Long studentId,
                                  @Param("offeringId") Long offeringId);

    int insert(Enrollment e);

    int updateScore(@Param("id") Long id,
                    @Param("score") java.math.BigDecimal score,
                    @Param("gradePoint") java.math.BigDecimal gradePoint);
}
