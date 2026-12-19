package com.recruitment.candidate.dao;

import com.recruitment.candidate.model.SkillDto;
import com.recruitment.candidate.model.StatusDto;

import java.util.List;

public interface LookupDao {
    List<StatusDto> findActiveStatuses();

    List<SkillDto> findActiveSkills();
}