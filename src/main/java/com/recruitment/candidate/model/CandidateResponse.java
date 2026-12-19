package com.recruitment.candidate.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CandidateResponse {
    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String currentTitle;
    private Integer yearsExperience;
    private String location;
    private BigDecimal expectedSalary;
    private Integer noticePeriodDays;
    private String summary;
    private StatusDto status;
    private List<SkillDto> skills = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime lastModified;
}