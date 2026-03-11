package com.interview.entity;

import lombok.Data;

@Data
public class InterviewDetail {
    private Integer id;
    private Integer interviewResultId;
    private String questionType; // TECHNICAL or BUSINESS
    private Integer questionId;
    private String questionContent;
    private String referenceAnswer;
    private Integer score;
}
