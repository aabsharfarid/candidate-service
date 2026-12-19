package com.recruitment.candidate.dao;

import com.recruitment.candidate.model.SkillDto;
import com.recruitment.candidate.model.StatusDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class LookupDaoImpl implements LookupDao {
    @Autowired
    private NamedParameterJdbcTemplate jdbc;

    @Override
    public List<StatusDto> findActiveStatuses() {
        return jdbc.query(LookupQueries.FIND_ACTIVE_STATUSES, (rs, rowNum) ->
                new StatusDto(rs.getInt("id"), rs.getString("code"), rs.getString("label")));
    }

    @Override
    public List<SkillDto> findActiveSkills() {
        return jdbc.query(LookupQueries.FIND_ACTIVE_SKILLS, (rs, rowNum) ->
                new SkillDto(rs.getInt("id"), rs.getString("name")));
    }
}