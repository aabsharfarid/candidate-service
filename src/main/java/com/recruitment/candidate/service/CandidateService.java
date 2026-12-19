package com.recruitment.candidate.service;

import com.recruitment.candidate.model.CandidateRequest;
import com.recruitment.candidate.model.CandidateResponse;
import com.recruitment.candidate.model.CandidateSearchCriteria;
import com.recruitment.candidate.model.CandidateSearchResponse;

public interface CandidateService {
    int addCandidate(CandidateRequest request);

    void updateCandidate(int candidateId, CandidateRequest request);

    void deleteCandidate(int candidateId);

    CandidateResponse getCandidate(int candidateId);

    CandidateSearchResponse searchCandidates(CandidateSearchCriteria criteria);
}