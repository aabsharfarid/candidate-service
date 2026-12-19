

package com.recruitment.candidate.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.recruitment.candidate.model.SkillDto;
import com.recruitment.candidate.model.StatusDto;
import com.recruitment.candidate.service.LookupService;

/** Dropdown data: the ids returned here are the ones to send as statusId and skillIds. */
@RestController
@RequestMapping("/api/lookups")
public class LookupController {

    @Autowired
    private LookupService lookupService;

    @GetMapping("/getStatuses")
    public List<StatusDto> getStatuses() {
        return lookupService.getStatuses();
    }

    @GetMapping("/getSkills")
    public List<SkillDto> getSkills() {
        return lookupService.getSkills();
    }
}


