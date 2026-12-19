package com.recruitment.candidate.dao;

public final class CandidateQueries {
    private CandidateQueries() {
    }

    public static final String INSERT_CANDIDATE = """
            INSERT INTO candidate (first_name, last_name, email, phone, current_title, years_experience,
                                   location, expected_salary, notice_period_days, summary, status_id)
            VALUES (:firstName, :lastName, :email, :phone, :currentTitle, :yearsExperience,
                    :location, :expectedSalary, :noticePeriodDays, :summary, :statusId)
            """;

    public static final String INSERT_CANDIDATE_SKILL = """
            INSERT INTO candidate_skill (candidate_id, skill_id) VALUES (:candidateId, :skillId)
            """;

    public static final String UPDATE_CANDIDATE = """
            UPDATE candidate
               SET first_name = :firstName, last_name = :lastName, email = :email, phone = :phone,
                   current_title = :currentTitle, years_experience = :yearsExperience,
                   location = :location, expected_salary = :expectedSalary,
                   notice_period_days = :noticePeriodDays, summary = :summary,
                   status_id = :statusId, last_modified = CURRENT_TIMESTAMP
             WHERE id = :id
            """;

    public static final String DELETE_CANDIDATE_SKILLS = """
            DELETE FROM candidate_skill WHERE candidate_id = :candidateId
            """;

    public static final String FIND_CANDIDATE_BY_ID = """
            SELECT c.id, c.first_name, c.last_name, c.email, c.phone, c.current_title, c.years_experience,
                   c.location, c.expected_salary, c.notice_period_days, c.summary, c.created_at, c.last_modified,
                   st.id AS status_id, st.code AS status_code, st.label AS status_label,
                   sk.id AS skill_id, sk.name AS skill_name
              FROM candidate c
              JOIN candidate_status st ON st.id = c.status_id
              LEFT JOIN candidate_skill cs ON cs.candidate_id = c.id
              LEFT JOIN skill sk ON sk.id = cs.skill_id
             WHERE c.id = :id
             ORDER BY sk.name
            """;

    public static final String ARCHIVE_CANDIDATE = """
            INSERT INTO candidate_archive (candidate_id, first_name, last_name, email, phone)
            SELECT id, first_name, last_name, email, phone FROM candidate WHERE id = :id
            """;

    public static final String DELETE_CANDIDATE = """
            DELETE FROM candidate WHERE id = :id
            """;

    public static final String SEARCH_CANDIDATES = """
            SELECT c.id, c.first_name, c.last_name, c.email, c.phone, c.current_title, c.years_experience,
                   c.location, c.expected_salary, c.notice_period_days, c.summary, c.created_at, c.last_modified,
                   st.id AS status_id, st.code AS status_code, st.label AS status_label
              FROM candidate c
              JOIN candidate_status st ON st.id = c.status_id
             WHERE 1 = 1
            """;

    public static final String COUNT_CANDIDATES = """
            SELECT COUNT(*) FROM candidate c WHERE 1 = 1
            """;

    public static final String FIND_SKILLS_BY_CANDIDATE_IDS = """
            SELECT cs.candidate_id, sk.id AS skill_id, sk.name AS skill_name
              FROM candidate_skill cs
              JOIN skill sk ON sk.id = cs.skill_id
             WHERE cs.candidate_id IN (:ids)
             ORDER BY sk.name
            """;

    public static final String FILTER_TEXT = """
             AND (LOWER(c.first_name) LIKE :q ESCAPE '\\'
               OR LOWER(c.last_name) LIKE :q ESCAPE '\\'
               OR LOWER(c.email) LIKE :q ESCAPE '\\'
               OR LOWER(c.current_title) LIKE :q ESCAPE '\\'
               OR LOWER(c.summary) LIKE :q ESCAPE '\\')
            """;

    public static final String FILTER_STATUS = """
             AND c.status_id = :statusId
            """;

    public static final String FILTER_SKILLS = """
             AND c.id IN (SELECT cs.candidate_id FROM candidate_skill cs
                           WHERE cs.skill_id IN (:skillIds)
                           GROUP BY cs.candidate_id
                          HAVING COUNT(DISTINCT cs.skill_id) = :skillCount)
            """;

    public static final String FILTER_LOCATIONS = """
             AND LOWER(c.location) IN (:locations)
            """;

    public static final String FILTER_MIN_EXPERIENCE = """
             AND c.years_experience >= :minExperience
            """;

    public static final String FILTER_MAX_EXPERIENCE = """
             AND c.years_experience <= :maxExperience
            """;

    public static final String FILTER_MIN_SALARY = """
             AND c.expected_salary >= :minSalary
            """;

    public static final String FILTER_MAX_SALARY = """
             AND c.expected_salary <= :maxSalary
            """;

    public static final String FILTER_MAX_NOTICE = """
             AND c.notice_period_days <= :maxNoticeDays
            """;
}