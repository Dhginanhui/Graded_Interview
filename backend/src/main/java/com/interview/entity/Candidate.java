package com.interview.entity;

import lombok.Data;

@Data
public class Candidate {
    private Integer id;
    private String name;
    private String companyName;
    private String responsibleSystem;
    private String level;
    private String position;
}
