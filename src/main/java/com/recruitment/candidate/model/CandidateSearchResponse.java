package com.recruitment.candidate.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateSearchResponse {
    private List<CandidateResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}