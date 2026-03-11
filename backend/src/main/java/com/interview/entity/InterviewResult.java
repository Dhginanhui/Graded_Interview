package com.interview.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InterviewResult {
    private Integer id;
    private Integer candidateId;
    private String candidateName;
    private LocalDateTime interviewTime;
    private String interviewLevel;
    private String interviewPosition;
    private Integer totalScore;
    private String gradingResult;
}
