package com.interview.service;

import com.interview.entity.Candidate;
import com.interview.entity.InterviewDetail;
import com.interview.entity.InterviewResult;
import java.util.List;
import java.util.Map;

public interface InterviewService {
    Map<String, Object> startInterview(Candidate candidate);
    void submitScore(Integer detailId, Integer score);
    InterviewResult finishInterview(Integer resultId);
    List<InterviewResult> getAllResults();
    InterviewResult getResultById(Integer id);
    List<InterviewDetail> getDetailsByResultId(Integer resultId);
    Map<String, Object> getInterviewData(Integer interviewId);
    void updateGradingResult(Integer resultId, String gradingResult);
    Map<String, Object> replaceQuestion(Integer detailId, String interviewLevel, String interviewPosition);
}
