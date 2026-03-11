package com.interview.service.impl;

import com.interview.entity.*;
import com.interview.mapper.*;
import com.interview.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InterviewServiceImpl implements InterviewService {

    @Autowired
    private CandidateMapper candidateMapper;
    @Autowired
    private InterviewResultMapper interviewResultMapper;
    @Autowired
    private InterviewDetailMapper interviewDetailMapper;
    @Autowired
    private TechnicalQuestionMapper technicalQuestionMapper;
    @Autowired
    private BusinessQuestionMapper businessQuestionMapper;

    @Override
    @Transactional
    public Map<String, Object> startInterview(Candidate candidate) {
        // 1. Update or Insert Candidate
        if (candidate.getId() != null) {
            candidateMapper.update(candidate);
        } else {
            candidateMapper.insert(candidate);
        }

        // 2. Create InterviewResult
        InterviewResult result = new InterviewResult();
        result.setCandidateId(candidate.getId());
        result.setCandidateName(candidate.getName());
        result.setInterviewTime(LocalDateTime.now());
        result.setInterviewLevel(candidate.getLevel());
        result.setInterviewPosition(candidate.getPosition());
        result.setTotalScore(0);
        // Default grading result to null or empty
        interviewResultMapper.insert(result);

        // 3. Extract Questions
        // 3.1 Technical Questions (5)
        List<TechnicalQuestion> techQuestions = technicalQuestionMapper.selectByLevelAndPosition(
                candidate.getLevel(), candidate.getPosition());
        
        for (TechnicalQuestion q : techQuestions) {
            InterviewDetail detail = new InterviewDetail();
            detail.setInterviewResultId(result.getId());
            detail.setQuestionType("TECHNICAL");
            detail.setQuestionId(q.getId());
            detail.setQuestionContent(q.getQuestion());
            detail.setReferenceAnswer(q.getReferenceAnswer());
            detail.setScore(0);
            interviewDetailMapper.insert(detail);
        }

        // 3.2 Business Questions (2)
        List<BusinessQuestion> bizQuestions = businessQuestionMapper.selectRandom();
        for (BusinessQuestion q : bizQuestions) {
            InterviewDetail detail = new InterviewDetail();
            detail.setInterviewResultId(result.getId());
            detail.setQuestionType("BUSINESS");
            detail.setQuestionId(q.getId());
            detail.setQuestionContent(q.getQuestion());
            detail.setReferenceAnswer(q.getReferenceAnswer());
            detail.setScore(0);
            interviewDetailMapper.insert(detail);
        }

        // 4. Return Data
        Map<String, Object> response = new HashMap<>();
        response.put("interviewId", result.getId());
        // Return all details for the frontend to manage progress
        List<InterviewDetail> details = interviewDetailMapper.selectByInterviewResultId(result.getId());
        response.put("questions", details);
        
        return response;
    }

    @Override
    public void submitScore(Integer detailId, Integer score) {
        InterviewDetail detail = new InterviewDetail();
        detail.setId(detailId);
        detail.setScore(score);
        interviewDetailMapper.updateScore(detail);
    }

    @Override
    @Transactional
    public InterviewResult finishInterview(Integer resultId) {
        List<InterviewDetail> details = interviewDetailMapper.selectByInterviewResultId(resultId);
        int totalScore = details.stream().mapToInt(InterviewDetail::getScore).sum();
        
        InterviewResult result = interviewResultMapper.selectById(resultId);
        result.setTotalScore(totalScore);
        // Default grading result same as interview level initially? Or leave blank?
        // User said: "定级结果可修改...定级结果只能等于或低于面试级别"
        // Let's set it to interview level by default, user can change it later.
        if (result.getGradingResult() == null) {
             result.setGradingResult(result.getInterviewLevel());
        }
        
        interviewResultMapper.update(result);
        return result;
    }

    @Override
    public List<InterviewResult> getAllResults() {
        return interviewResultMapper.selectAll();
    }

    @Override
    public InterviewResult getResultById(Integer id) {
        return interviewResultMapper.selectById(id);
    }

    @Override
    public List<InterviewDetail> getDetailsByResultId(Integer resultId) {
        return interviewDetailMapper.selectByInterviewResultId(resultId);
    }

    @Override
    public Map<String, Object> getInterviewData(Integer interviewId) {
        Map<String, Object> response = new HashMap<>();
        
        // Get Basic Info
        InterviewResult result = interviewResultMapper.selectById(interviewId);
        if (result != null) {
            response.put("id", result.getId());
            response.put("candidateName", result.getCandidateName());
            response.put("interviewLevel", result.getInterviewLevel());
            response.put("interviewPosition", result.getInterviewPosition());
            
            // Get Questions
            List<InterviewDetail> questions = interviewDetailMapper.selectByInterviewResultId(interviewId);
            response.put("questions", questions);
        }
        
        return response;
    }

    @Override
    public void updateGradingResult(Integer resultId, String gradingResult) {
        InterviewResult result = interviewResultMapper.selectById(resultId);
        // Validation: gradingResult <= interviewLevel
        // Assuming Levels: 初级, 中级, 高级. 
        // Logic: Senior > Intermediate > Junior
        // If current is Senior, can be Senior, Intermediate, Junior.
        // If current is Intermediate, can be Intermediate, Junior.
        // If current is Junior, can be Junior.
        
        // Simple validation check (can be improved)
        if (isValidGrading(result.getInterviewLevel(), gradingResult)) {
            result.setGradingResult(gradingResult);
            interviewResultMapper.update(result);
        } else {
            throw new IllegalArgumentException("Grading result cannot be higher than interview level");
        }
    }
    
    private boolean isValidGrading(String interviewLevel, String gradingResult) {
        Map<String, Integer> levelMap = new HashMap<>();
        levelMap.put("初级", 1);
        levelMap.put("中级", 2);
        levelMap.put("高级", 3);
        
        int interviewVal = levelMap.getOrDefault(interviewLevel, 0);
        int gradingVal = levelMap.getOrDefault(gradingResult, 0);
        
        return gradingVal <= interviewVal;
    }
    
    @Override
    @Transactional
    public Map<String, Object> replaceQuestion(Integer detailId, String interviewLevel, String interviewPosition) {
        // 获取当前题目详情
        InterviewDetail currentDetail = interviewDetailMapper.selectById(detailId);
        if (currentDetail == null) {
            throw new RuntimeException("题目不存在");
        }
        
        // 根据题目类型获取新题目
        if ("TECHNICAL".equals(currentDetail.getQuestionType())) {
            // 获取新的技术题目（排除当前题目）
            List<TechnicalQuestion> newQuestions = technicalQuestionMapper.selectRandomByLevelAndPosition(
                interviewLevel, interviewPosition, currentDetail.getQuestionId());
            
            if (!newQuestions.isEmpty()) {
                TechnicalQuestion newQuestion = newQuestions.get(0);
                
                // 更新当前题目的内容
                currentDetail.setQuestionId(newQuestion.getId());
                currentDetail.setQuestionContent(newQuestion.getQuestion());
                currentDetail.setReferenceAnswer(newQuestion.getReferenceAnswer());
                // 重置分数为 5
                currentDetail.setScore(5);
                
                interviewDetailMapper.update(currentDetail);
            }
        } else if ("BUSINESS".equals(currentDetail.getQuestionType())) {
            // 获取新的业务题目（排除当前题目）
            List<BusinessQuestion> newQuestions = businessQuestionMapper.selectRandomExclude(currentDetail.getQuestionId());
            
            if (!newQuestions.isEmpty()) {
                BusinessQuestion newQuestion = newQuestions.get(0);
                
                // 更新当前题目的内容
                currentDetail.setQuestionId(newQuestion.getId());
                currentDetail.setQuestionContent(newQuestion.getQuestion());
                currentDetail.setReferenceAnswer(newQuestion.getReferenceAnswer());
                // 重置分数为 5
                currentDetail.setScore(5);
                
                interviewDetailMapper.update(currentDetail);
            }
        }
        
        // 返回更新后的题目信息
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("updatedDetail", currentDetail);
        return response;
    }
}
