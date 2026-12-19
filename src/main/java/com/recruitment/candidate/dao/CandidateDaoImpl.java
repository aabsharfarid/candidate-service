package com.recruitment.candidate.dao;

import com.recruitment.candidate.model.CandidateRequest;
import com.recruitment.candidate.model.CandidateResponse;
import com.recruitment.candidate.model.CandidateSearchCriteria;
import com.recruitment.candidate.model.SkillDto;
import com.recruitment.candidate.model.StatusDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Repository
public class CandidateDaoImpl implements CandidateDao {
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "firstName", "c.first_name",
            "yearsExperience", "c.years_experience",
            "expectedSalary", "c.expected_salary",
            "noticePeriodDays", "c.notice_period_days",
            "createdAt", "c.created_at");

    @Autowired
    private NamedParameterJdbcTemplate jdbc;

    private MapSqlParameterSource candidateParams(CandidateRequest request) {
        return new MapSqlParameterSource()
                .addValue("firstName", request.getFirstName())
                .addValue("lastName", request.getLastName())
                .addValue("email", request.getEmail())
                .addValue("phone", request.getPhone())
                .addValue("currentTitle", request.getCurrentTitle())
                .addValue("yearsExperience", request.getYearsExperience())
                .addValue("location", request.getLocation())
                .addValue("expectedSalary", request.getExpectedSalary())
                .addValue("noticePeriodDays", request.getNoticePeriodDays())
                .addValue("summary", request.getSummary())
                .addValue("statusId", request.getStatusId());
    }

    @Override
    public int insertCandidate(CandidateRequest request) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(CandidateQueries.INSERT_CANDIDATE, candidateParams(request), keyHolder, new String[]{"id"});
        return keyHolder.getKey().intValue();
    }

    @Override
    public void insertCandidateSkills(int candidateId, Collection<Integer> skillIds) {
        MapSqlParameterSource[] parameters = skillIds.stream()
                .map(skillId -> new MapSqlParameterSource()
                        .addValue("candidateId", candidateId)
                        .addValue("skillId", skillId))
                .toArray(MapSqlParameterSource[]::new);
        jdbc.batchUpdate(CandidateQueries.INSERT_CANDIDATE_SKILL, parameters);
    }

    @Override
    public int updateCandidate(int candidateId, CandidateRequest request) {
        return jdbc.update(CandidateQueries.UPDATE_CANDIDATE,
                candidateParams(request).addValue("id", candidateId));
    }

    @Override
    public void deleteCandidateSkills(int candidateId) {
        jdbc.update(CandidateQueries.DELETE_CANDIDATE_SKILLS,
                new MapSqlParameterSource("candidateId", candidateId));
    }

    @Override
    public int archiveCandidate(int candidateId) {
        return jdbc.update(CandidateQueries.ARCHIVE_CANDIDATE,
                new MapSqlParameterSource("id", candidateId));
    }

    @Override
    public void deleteCandidate(int candidateId) {
        jdbc.update(CandidateQueries.DELETE_CANDIDATE,
                new MapSqlParameterSource("id", candidateId));
    }

    @Override
    public CandidateResponse findCandidateById(int candidateId) {
        ResultSetExtractor<CandidateResponse> extractor = rs -> {
            CandidateResponse candidate = null;
            while (rs.next()) {
                if (candidate == null) {
                    candidate = mapCandidate(rs);
                }
                Integer skillId = rs.getObject("skill_id", Integer.class);
                if (skillId != null) {
                    candidate.getSkills().add(new SkillDto(skillId, rs.getString("skill_name")));
                }
            }
            return candidate;
        };
        return jdbc.query(CandidateQueries.FIND_CANDIDATE_BY_ID,
                new MapSqlParameterSource("id", candidateId), extractor);
    }

    private CandidateResponse mapCandidate(ResultSet rs) throws SQLException {
        CandidateResponse candidate = new CandidateResponse();
        candidate.setId(rs.getInt("id"));
        candidate.setFirstName(rs.getString("first_name"));
        candidate.setLastName(rs.getString("last_name"));
        candidate.setEmail(rs.getString("email"));
        candidate.setPhone(rs.getString("phone"));
        candidate.setCurrentTitle(rs.getString("current_title"));
        candidate.setYearsExperience(rs.getInt("years_experience"));
        candidate.setLocation(rs.getString("location"));
        candidate.setExpectedSalary(rs.getBigDecimal("expected_salary"));
        candidate.setNoticePeriodDays(rs.getObject("notice_period_days", Integer.class));
        candidate.setSummary(rs.getString("summary"));
        candidate.setStatus(new StatusDto(rs.getInt("status_id"), rs.getString("status_code"),
                rs.getString("status_label")));
        candidate.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        candidate.setLastModified(rs.getTimestamp("last_modified").toLocalDateTime());
        return candidate;
    }

    private String buildFilters(CandidateSearchCriteria criteria, MapSqlParameterSource params) {
        StringBuilder filters = new StringBuilder();
        if (StringUtils.hasText(criteria.getQ())) {
            filters.append(CandidateQueries.FILTER_TEXT);
            params.addValue("q", "%" + escapeLike(criteria.getQ().trim().toLowerCase()) + "%");
        }
        if (criteria.getStatusId() != null) {
            filters.append(CandidateQueries.FILTER_STATUS);
            params.addValue("statusId", criteria.getStatusId());
        }
        if (criteria.getSkillIds() != null && !criteria.getSkillIds().isEmpty()) {
            Set<Integer> skillIds = new HashSet<>(criteria.getSkillIds());
            filters.append(CandidateQueries.FILTER_SKILLS);
            params.addValue("skillIds", skillIds);
            params.addValue("skillCount", skillIds.size());
        }
        if (criteria.getLocations() != null && !criteria.getLocations().isEmpty()) {
            List<String> locations = criteria.getLocations().stream()
                    .map(location -> location.trim().toLowerCase())
                    .toList();
            filters.append(CandidateQueries.FILTER_LOCATIONS);
            params.addValue("locations", locations);
        }
        if (criteria.getMinExperience() != null) {
            filters.append(CandidateQueries.FILTER_MIN_EXPERIENCE);
            params.addValue("minExperience", criteria.getMinExperience());
        }
        if (criteria.getMaxExperience() != null) {
            filters.append(CandidateQueries.FILTER_MAX_EXPERIENCE);
            params.addValue("maxExperience", criteria.getMaxExperience());
        }
        if (criteria.getMinSalary() != null) {
            filters.append(CandidateQueries.FILTER_MIN_SALARY);
            params.addValue("minSalary", criteria.getMinSalary());
        }
        if (criteria.getMaxSalary() != null) {
            filters.append(CandidateQueries.FILTER_MAX_SALARY);
            params.addValue("maxSalary", criteria.getMaxSalary());
        }
        if (criteria.getMaxNoticeDays() != null) {
            filters.append(CandidateQueries.FILTER_MAX_NOTICE);
            params.addValue("maxNoticeDays", criteria.getMaxNoticeDays());
        }
        return filters.toString();
    }

    private String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    @Override
    public long countCandidates(CandidateSearchCriteria criteria) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        return jdbc.queryForObject(CandidateQueries.COUNT_CANDIDATES + buildFilters(criteria, params),
                params, Long.class);
    }

    @Override
    public List<CandidateResponse> searchCandidates(CandidateSearchCriteria criteria) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String direction = "desc".equalsIgnoreCase(criteria.getSortDir()) ? "DESC" : "ASC";
        String sql = CandidateQueries.SEARCH_CANDIDATES + buildFilters(criteria, params)
                + " ORDER BY " + SORT_COLUMNS.get(criteria.getSortBy()) + " " + direction
                + ", c.id OFFSET :offset ROWS FETCH NEXT :size ROWS ONLY";
        long offset = (long) criteria.getPage() * criteria.getSize();
        params.addValue("offset", offset).addValue("size", criteria.getSize());
        List<CandidateResponse> candidates = jdbc.query(sql, params, (rs, rowNum) -> mapCandidate(rs));
        if (!candidates.isEmpty()) {
            attachSkills(candidates);
        }
        return candidates;
    }

    private void attachSkills(List<CandidateResponse> candidates) {
        Map<Integer, CandidateResponse> candidatesById = new LinkedHashMap<>();
        for (CandidateResponse candidate : candidates) {
            candidatesById.put(candidate.getId(), candidate);
        }
        MapSqlParameterSource params = new MapSqlParameterSource("ids", candidatesById.keySet());
        RowCallbackHandler callback = rs -> {
            CandidateResponse candidate = candidatesById.get(rs.getInt("candidate_id"));
            candidate.getSkills().add(new SkillDto(rs.getInt("skill_id"), rs.getString("skill_name")));
        };
        jdbc.query(CandidateQueries.FIND_SKILLS_BY_CANDIDATE_IDS, params, callback);
    }
}