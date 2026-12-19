package com.recruitment.candidate.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateRequest {
    @NotBlank(message = "firstName is required")
    @Size(max = 100, message = "firstName must be at most 100 characters")
    private String firstName;

    @NotBlank(message = "lastName is required")
    @Size(max = 100, message = "lastName must be at most 100 characters")
    private String lastName;

    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    @Size(max = 254, message = "email must be at most 254 characters")
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "phone must be exactly 10 digits")
    private String phone;

    @Size(max = 100, message = "currentTitle must be at most 100 characters")
    private String currentTitle;

    @NotNull(message = "yearsExperience is required")
    @Min(value = 0, message = "yearsExperience must be between 0 and 60")
    @Max(value = 60, message = "yearsExperience must be between 0 and 60")
    private Integer yearsExperience;

    @Size(max = 100, message = "location must be at most 100 characters")
    private String location;

    @DecimalMin(value = "0.0", message = "expectedSalary must not be negative")
    @Digits(integer = 10, fraction = 2, message = "expectedSalary allows up to 10 digits and 2 decimals")
    private BigDecimal expectedSalary;

    @Min(value = 0, message = "noticePeriodDays must be between 0 and 365")
    @Max(value = 365, message = "noticePeriodDays must be between 0 and 365")
    private Integer noticePeriodDays;

    @Size(max = 2000, message = "summary must be at most 2000 characters")
    private String summary;

    @NotNull(message = "statusId is required")
    private Integer statusId;

    @Size(max = 30, message = "a candidate can have at most 30 skills")
    private List<Integer> skillIds;
}