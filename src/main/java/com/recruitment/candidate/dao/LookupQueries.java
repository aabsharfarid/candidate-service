package com.recruitment.candidate.dao;

public final class LookupQueries {
    private LookupQueries() {
    }

    public static final String FIND_ACTIVE_STATUSES = """
            SELECT id, code, label FROM candidate_status WHERE active = TRUE ORDER BY sort_order
            """;

    public static final String FIND_ACTIVE_SKILLS = """
            SELECT id, name FROM skill WHERE active = TRUE ORDER BY name
            """;
}