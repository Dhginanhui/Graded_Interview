package com.interview.entity;

import lombok.Data;

@Data
public class TechnicalQuestion {
    private Integer id;
    private String level;
    private String position;
    private String question;
    private String referenceAnswer;
}
