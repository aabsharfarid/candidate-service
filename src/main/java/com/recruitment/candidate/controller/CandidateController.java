package com.recruitment.candidate.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.recruitment.candidate.model.CandidateRequest;
import com.recruitment.candidate.model.CandidateResponse;
import com.recruitment.candidate.model.CandidateSearchCriteria;
import com.recruitment.candidate.model.CandidateSearchResponse;
import com.recruitment.candidate.service.CandidateService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    @Autowired
    private CandidateService candidateService;

    @PostMapping("/addCandidate")
    public ResponseEntity<Map<String, Integer>> addCandidate(@Valid @RequestBody CandidateRequest request) {
        int candidateId = candidateService.addCandidate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("candidateId", candidateId));
    }

    @PutMapping("/updateCandidate/{candidateId}")
    public ResponseEntity<Map<String, Integer>> updateCandidate(@PathVariable int candidateId,
            @Valid @RequestBody CandidateRequest request) {
        candidateService.updateCandidate(candidateId, request);
        return ResponseEntity.ok(Map.of("candidateId", candidateId));
    }

    /** Archives and deletes a candidate. Returns 204 on success and 404 when the id does not exist. */
            @DeleteMapping("/deleteCandidate/{candidateId}")
    public ResponseEntity<Void> deleteCandidate(@PathVariable int candidateId) {
        candidateService.deleteCandidate(candidateId);
        return ResponseEntity.noContent().build();  
    }

    /** Returns one candidate with its status and skills, or 404 when the id does not exist. */
            @GetMapping("/getCandidate/{candidateId}")
    public ResponseEntity<CandidateResponse> getCandidate(@PathVariable int candidateId) {
        return ResponseEntity.ok(candidateService.getCandidate(candidateId));
    }

    @GetMapping("/searchCandidates")
    public ResponseEntity<CandidateSearchResponse> searchCandidates(@Valid CandidateSearchCriteria criteria) {
        return ResponseEntity.ok(candidateService.searchCandidates(criteria));
    }
}
