package com.interview.mapper;

import com.interview.entity.TechnicalQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TechnicalQuestionMapper {
    int insert(TechnicalQuestion question);
    List<TechnicalQuestion> selectAll();
    List<TechnicalQuestion> selectByLevelAndPosition(@Param("level") String level, @Param("position") String position);
    TechnicalQuestion selectById(Integer id);
    List<TechnicalQuestion> selectRandomByLevelAndPosition(@Param("level") String level, @Param("position") String position, @Param("excludeId") Integer excludeId);
}
