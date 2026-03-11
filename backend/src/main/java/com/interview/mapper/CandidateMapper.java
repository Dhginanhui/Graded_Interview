package com.interview.mapper;

import com.interview.entity.Candidate;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface CandidateMapper {
    int insert(Candidate candidate);
    int update(Candidate candidate);
    int delete(Integer id);
    List<Candidate> selectAll();
    Candidate selectById(Integer id);
}
