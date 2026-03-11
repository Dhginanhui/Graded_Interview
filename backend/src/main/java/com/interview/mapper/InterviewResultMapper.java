package com.interview.mapper;

import com.interview.entity.InterviewResult;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface InterviewResultMapper {
    int insert(InterviewResult result);
    int update(InterviewResult result);
    InterviewResult selectById(Integer id);
    List<InterviewResult> selectAll();
}
