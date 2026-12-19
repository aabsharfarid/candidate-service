

package com.recruitment.candidate.dao;

import java.util.Collection;
import java.util.List;

import com.recruitment.candidate.model.CandidateRequest;
import com.recruitment.candidate.model.CandidateResponse;
import com.recruitment.candidate.model.CandidateSearchCriteria;

public interface CandidateDao {

    /** Inserts the candidate row and returns the generated id. */
    int insertCandidate(CandidateRequest request);

    /** Links the candidate to the given skills. */
    void insertCandidateSkills(int candidateId, Collection<Integer> skillIds);

    /** Updates the candidate row and returns the number of rows changed (0 when the id does not exist). */
    int updateCandidate(int candidateId, CandidateRequest request);

    /** Removes all skill links of the candidate. */
    void deleteCandidateSkills(int candidateId);

    /** Copies the candidate into the archive table and returns the rows copied (0 when the id does not exist). */
    int archiveCandidate(int candidateId);

    /** Deletes the candidate row; its skill links go with it. */
    void deleteCandidate(int candidateId);

    /** Returns the candidate with its status and skills, or null when the id does not exist. */
    CandidateResponse findCandidateById(int candidateId);

    /** Counts all candidates that match the filters in the criteria. */
    long countCandidates(CandidateSearchCriteria criteria);

    /** Returns the requested page of candidates that match the filters, with their skills. */
    List<CandidateResponse> searchCandidates(CandidateSearchCriteria criteria);
}


