package com.eduhub.academic.mapper;

import com.eduhub.academic.domain.CourseOffering;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OfferingMapper {

    CourseOffering selectById(@Param("id") Long id);

    /** 按学期 + 关键字检索开课（选课中心列表） */
    List<CourseOffering> search(@Param("term") String term, @Param("keyword") String keyword);

    /** 选课名额 +1（CAS：仅当未满时才成功，返回影响行数） */
    int incrEnrolledIfNotFull(@Param("id") Long id);

    /** 退课名额 -1 */
    int decrEnrolled(@Param("id") Long id);
}
