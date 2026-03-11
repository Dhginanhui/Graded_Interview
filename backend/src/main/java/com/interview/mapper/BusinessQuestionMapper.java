package com.interview.mapper;

import com.interview.entity.BusinessQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface BusinessQuestionMapper {
    int insert(BusinessQuestion question);
    List<BusinessQuestion> selectAll();
    List<BusinessQuestion> selectRandom();
    BusinessQuestion selectById(Integer id);
    List<BusinessQuestion> selectRandomExclude(@Param("excludeId") Integer excludeId);
}
