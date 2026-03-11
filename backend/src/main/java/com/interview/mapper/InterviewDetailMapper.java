package com.interview.mapper;

import com.interview.entity.InterviewDetail;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface InterviewDetailMapper {
    int insert(InterviewDetail detail);
    int updateScore(InterviewDetail detail);
    int update(InterviewDetail detail);
    List<InterviewDetail> selectByInterviewResultId(Integer interviewResultId);
    InterviewDetail selectById(Integer id);
}
