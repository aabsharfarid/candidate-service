package com.recruitment.candidate.service;

import com.recruitment.candidate.dao.CandidateDao;
import com.recruitment.candidate.exception.ResourceNotFoundException;
import com.recruitment.candidate.model.CandidateRequest;
import com.recruitment.candidate.model.CandidateResponse;
import com.recruitment.candidate.model.CandidateSearchCriteria;
import com.recruitment.candidate.model.CandidateSearchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

@Service
public class CandidateServiceImpl implements CandidateService {
    private static final Logger log = LoggerFactory.getLogger(CandidateServiceImpl.class);

    @Autowired
    private CandidateDao candidateDao;

    private void normalize(CandidateRequest request) {
        request.setFirstName(request.getFirstName().trim());
        request.setLastName(request.getLastName().trim());
        request.setEmail(request.getEmail().trim().toLowerCase());
    }

    private void saveSkills(int candidateId, CandidateRequest request) {
        if (request.getSkillIds() != null && !request.getSkillIds().isEmpty()) {
            candidateDao.insertCandidateSkills(candidateId, new LinkedHashSet<>(request.getSkillIds()));
        }
    }

    @Override
    @Transactional
    public int addCandidate(CandidateRequest request) {
        normalize(request);
        int id = candidateDao.insertCandidate(request);
        saveSkills(id, request);
        log.info("Candidate added with id={}", id);
        return id;
    }

    @Override
    @Transactional
    public void updateCandidate(int candidateId, CandidateRequest request) {
        normalize(request);
        if (candidateDao.updateCandidate(candidateId, request) == 0) {
            throw new ResourceNotFoundException("Candidate not found with id " + candidateId);
        }
        if (request.getSkillIds() != null) {
            candidateDao.deleteCandidateSkills(candidateId);
            saveSkills(candidateId, request);
        }
        log.info("Candidate updated with id={}", candidateId);
    }

    @Override
    @Transactional
    public void deleteCandidate(int candidateId) {
        if (candidateDao.archiveCandidate(candidateId) == 0) {
            throw new ResourceNotFoundException("Candidate not found with id " + candidateId);
        }
        candidateDao.deleteCandidate(candidateId);
        log.info("Candidate deleted and archived, id={}", candidateId);
    }

    @Override
    public CandidateResponse getCandidate(int candidateId) {
        CandidateResponse candidate = candidateDao.findCandidateById(candidateId);
        if (candidate == null) {
            throw new ResourceNotFoundException("Candidate not found with id " + candidateId);
        }
        return candidate;
    }

    @Override
    public CandidateSearchResponse searchCandidates(CandidateSearchCriteria criteria) {
        long total = candidateDao.countCandidates(criteria);
        List<CandidateResponse> content = total == 0 ? List.of() : candidateDao.searchCandidates(criteria);
        int totalPages = (int) Math.ceil((double) total / criteria.getSize());
        return new CandidateSearchResponse(content, criteria.getPage(), criteria.getSize(), total, totalPages);
    }
}