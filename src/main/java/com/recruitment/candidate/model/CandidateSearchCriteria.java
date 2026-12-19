package com.recruitment.candidate.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CandidateSearchCriteria {
    @Size(max = 100, message = "q must be at most 100 characters")
    private String q;
    private Integer statusId;
    @Size(max = 30, message = "at most 30 skillIds")
    private List<Integer> skillIds;
    @Size(max = 20, message = "at most 20 locations")
    private List<String> locations;
    private Integer minExperience;
    private Integer maxExperience;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private Integer maxNoticeDays;
    @Min(value = 0, message = "page must be 0 or more")
    private int page = 0;
    @Min(value = 1, message = "size must be between 1 and 100")
    @Max(value = 100, message = "size must be between 1 and 100")
    private int size = 20;
    @Pattern(regexp = "firstName|yearsExperience|expectedSalary|noticePeriodDays|createdAt", message = "sortBy must be one of firstName, yearsExperience, expectedSalary, noticePeriodDays, createdAt")
    private String sortBy = "createdAt";
    @Pattern(regexp = "(?i)asc|desc", message = "sortDir must be asc or desc")
    private String sortDir = "desc";
}