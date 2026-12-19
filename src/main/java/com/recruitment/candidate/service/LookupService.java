package com.recruitment.candidate.service;

import com.recruitment.candidate.model.SkillDto;
import com.recruitment.candidate.model.StatusDto;

import java.util.List;

public interface LookupService {
    List<StatusDto> getStatuses();

    List<SkillDto> getSkills();
}