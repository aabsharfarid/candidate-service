package com.recruitment.candidate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CandidateServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void clearCandidateData() {
        jdbc.update("DELETE FROM candidate_archive");
        jdbc.update("DELETE FROM candidate");
    }

    @Test
    void contextLoads() {
    }

    @Test
    void lookupEndpointsReturnSeededValues() throws Exception {
        mockMvc.perform(get("/api/lookups/getStatuses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("NEW"));

        mockMvc.perform(get("/api/lookups/getSkills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("AWS"));
    }

    @Test
    void candidateCrudPreservesOrClearsSkillsAndArchivesOnDelete() throws Exception {
        int statusId = statusId();
        int javaSkillId = skillId("Java");
        int sqlSkillId = skillId("SQL");
        int candidateId = createCandidate("  Ada  ", "ADA.CRUD@example.com", statusId,
                List.of(javaSkillId, sqlSkillId));

        mockMvc.perform(get("/api/candidates/getCandidate/{id}", candidateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.email").value("ada.crud@example.com"))
                .andExpect(jsonPath("$.skills.length()").value(2));

        mockMvc.perform(put("/api/candidates/updateCandidate/{id}", candidateId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(candidateJson("Grace", "ada.crud@example.com", statusId, null)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/candidates/getCandidate/{id}", candidateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Grace"))
                .andExpect(jsonPath("$.skills.length()").value(2));

        mockMvc.perform(put("/api/candidates/updateCandidate/{id}", candidateId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(candidateJson("Grace", "ada.crud@example.com", statusId, List.of())))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/candidates/getCandidate/{id}", candidateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skills.length()").value(0));

        mockMvc.perform(delete("/api/candidates/deleteCandidate/{id}", candidateId))
                .andExpect(status().isNoContent());
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM candidate_archive WHERE candidate_id = ?", Integer.class, candidateId));
        mockMvc.perform(get("/api/candidates/getCandidate/{id}", candidateId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void searchAppliesFiltersAndPaginatesResults() throws Exception {
        int statusId = statusId();
        int javaSkillId = skillId("Java");
        int sqlSkillId = skillId("SQL");
        createCandidate("Ava One", "ava.one@example.com", statusId, List.of(javaSkillId, sqlSkillId));
        createCandidate("Ava Two", "ava.two@example.com", statusId, List.of(javaSkillId, sqlSkillId));
        createCandidate("Ava Three", "ava.three@example.com", statusId, List.of(javaSkillId));

        searchPage(javaSkillId, sqlSkillId, 0)
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].email").value("ava.one@example.com"));
        searchPage(javaSkillId, sqlSkillId, 1)
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].email").value("ava.two@example.com"));
    }

    @Test
    void invalidRequestsDuplicateEmailsAndMissingCandidatesReturnExpectedErrors() throws Exception {
        mockMvc.perform(post("/api/candidates/addCandidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"lastName\":\"Tester\",\"email\":\"bad-email\",\"yearsExperience\":-1,\"statusId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));

        int statusId = statusId();
        createCandidate("Test", "duplicate@example.com", statusId, List.of());
        mockMvc.perform(post("/api/candidates/addCandidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(candidateJson("Test", "duplicate@example.com", statusId, List.of())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("DUPLICATE_EMAIL"));

        mockMvc.perform(post("/api/candidates/addCandidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(candidateJson("Test", "invalid-status@example.com", 999999, List.of())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REFERENCE"));

        mockMvc.perform(get("/api/candidates/getCandidate/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    private int createCandidate(String firstName, String email, int statusId, List<Integer> skillIds)
            throws Exception {
        mockMvc.perform(post("/api/candidates/addCandidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(candidateJson(firstName, email, statusId, skillIds)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.candidateId").isNumber());
        return jdbc.queryForObject("SELECT id FROM candidate WHERE email = ?", Integer.class,
                email.trim().toLowerCase());
    }

    private ResultActions searchPage(int javaSkillId, int sqlSkillId, int page) throws Exception {
        return mockMvc.perform(get("/api/candidates/searchCandidates")
                        .param("q", "Ava")
                        .param("locations", "London")
                        .param("skillIds", String.valueOf(javaSkillId), String.valueOf(sqlSkillId))
                        .param("page", String.valueOf(page))
                        .param("size", "1")
                        .param("sortBy", "firstName")
                        .param("sortDir", "asc"))
                .andExpect(status().isOk());
    }

    private String candidateJson(String firstName, String email, int statusId, List<Integer> skillIds) {
        String skillIdsJson = skillIds == null ? "" : ",\"skillIds\":" + skillIds;
        return "{\"firstName\":\"" + firstName + "\",\"lastName\":\"Tester\","
                + "\"email\":\"" + email + "\",\"currentTitle\":\"Java Engineer\","
                + "\"yearsExperience\":5,\"location\":\"London\",\"expectedSalary\":75000.00,"
                + "\"noticePeriodDays\":30,\"summary\":\"Experienced Java candidate\","
                + "\"statusId\":" + statusId + skillIdsJson + "}";
    }

    private int statusId() {
        return jdbc.queryForObject("SELECT id FROM candidate_status WHERE code = 'NEW'", Integer.class);
    }

    private int skillId(String name) {
        return jdbc.queryForObject("SELECT id FROM skill WHERE name = ?", Integer.class, name);
    }
}
