package com.recruitment.candidate.service;

import com.recruitment.candidate.dao.LookupDao;
import com.recruitment.candidate.model.SkillDto;
import com.recruitment.candidate.model.StatusDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LookupServiceImpl implements LookupService {
    @Autowired
    private LookupDao lookupDao;

    @Override
    public List<StatusDto> getStatuses() {
        return lookupDao.findActiveStatuses();
    }

    @Override
    public List<SkillDto> getSkills() {
        return lookupDao.findActiveSkills();
    }
}