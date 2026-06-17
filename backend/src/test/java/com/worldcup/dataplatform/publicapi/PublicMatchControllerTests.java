package com.worldcup.dataplatform.publicapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class PublicMatchControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private long snapshotId = 4000L;

    @Test
    void publicMatchListReturnsPublishedMatchesWithFilters() throws Exception {
        publishTeam(10L, "Argentina", "Argentina");
        publishTeam(11L, "France", "France");
        publishTeam(12L, "Brazil", "Brazil");
        publishMatch(1000L, 1L, 10L, 11L, "2026-06-12T19:00:00", "Stadium A", "Group Stage", "SCHEDULED", null, List.of());
        publishMatch(1001L, 1L, 12L, 10L, "2026-06-18T20:00:00", "Stadium B", "Group Stage", "FINISHED", "2-1", List.of());
        publishMatch(1002L, 2L, 10L, 11L, "2030-06-12T19:00:00", "Stadium C", "Group Stage", "SCHEDULED", null, List.of());

        mockMvc.perform(get("/api/public/matches")
                        .param("competitionId", "1")
                        .param("teamId", "10")
                        .param("status", "SCHEDULED")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].id").value(1000))
                .andExpect(jsonPath("$.data.list[0].competitionId").value(1))
                .andExpect(jsonPath("$.data.list[0].homeTeamName").value("Argentina"))
                .andExpect(jsonPath("$.data.list[0].awayTeamName").value("France"))
                .andExpect(jsonPath("$.data.list[0].matchTime").value("2026-06-12T19:00:00"));
    }

    @Test
    void publicMatchDetailDoesNotRequireBearerToken() throws Exception {
        publishTeam(10L, "Argentina", "Argentina");
        publishTeam(11L, "France", "France");
        publishMatch(1000L, 1L, 10L, 11L, "2026-06-12T19:00:00", "Stadium A", "Group Stage", "SCHEDULED", null, List.of(
                Map.of("minute", 12, "type", "GOAL", "teamId", 10)
        ));

        mockMvc.perform(get("/api/public/matches/{matchId}", 1000))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1000))
                .andExpect(jsonPath("$.data.competitionId").value(1))
                .andExpect(jsonPath("$.data.homeTeamId").value(10))
                .andExpect(jsonPath("$.data.awayTeamId").value(11))
                .andExpect(jsonPath("$.data.homeTeamName").value("Argentina"))
                .andExpect(jsonPath("$.data.awayTeamName").value("France"))
                .andExpect(jsonPath("$.data.matchTime").value("2026-06-12T19:00:00"))
                .andExpect(jsonPath("$.data.venue").value("Stadium A"))
                .andExpect(jsonPath("$.data.stageName").value("Group Stage"))
                .andExpect(jsonPath("$.data.status").value("SCHEDULED"))
                .andExpect(jsonPath("$.data.keyEvents[0].type").value("GOAL"));
    }

    @Test
    void publicMatchDetailReturnsNotFoundForUnpublishedMatch() throws Exception {
        mockMvc.perform(get("/api/public/matches/{matchId}", 404))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    private void publishTeam(Long id, String name, String country) {
        String entityId = String.valueOf(id);
        publishFact("TEAM", entityId, "name", name);
        publishFact("TEAM", entityId, "country", country);
    }

    private void publishMatch(
            Long id,
            Long competitionId,
            Long homeTeamId,
            Long awayTeamId,
            String matchTime,
            String venue,
            String stageName,
            String status,
            String score,
            List<Map<String, Object>> keyEvents
    ) {
        String entityId = String.valueOf(id);
        publishFact("MATCH", entityId, "competition_id", competitionId);
        publishFact("MATCH", entityId, "home_team_id", homeTeamId);
        publishFact("MATCH", entityId, "away_team_id", awayTeamId);
        publishFact("MATCH", entityId, "match_time", matchTime);
        publishFact("MATCH", entityId, "venue", venue);
        publishFact("MATCH", entityId, "stage_name", stageName);
        publishFact("MATCH", entityId, "status", status);
        publishFact("MATCH", entityId, "key_events", keyEvents);
        if (score != null) {
            publishFact("MATCH", entityId, "score", score);
        }
    }

    private void publishFact(String entityType, String entityId, String factKey, Object value) {
        long id = snapshotId++;
        jdbcTemplate.update("""
                INSERT INTO publication_snapshots (
                    id,
                    publication_batch_id,
                    entity_type,
                    entity_id,
                    fact_key,
                    snapshot_json,
                    snapshot_hash,
                    source_fact_id,
                    source_version,
                    is_current,
                    created_at,
                    updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, NULL, 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """,
                id,
                "PUB-" + entityType + "-" + entityId,
                entityType,
                entityId,
                factKey,
                snapshotPayload(entityType, entityId, factKey, value),
                "hash-" + entityType + "-" + entityId + "-" + factKey
        );
    }

    private String snapshotPayload(String entityType, String entityId, String factKey, Object value) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "publicationBatchId", "PUB-" + entityType + "-" + entityId,
                    "entityType", entityType,
                    "entityId", entityId,
                    "factKey", factKey,
                    "valueType", "OBJECT",
                    "valueJson", Map.of("value", value),
                    "publishState", "PUBLISHED",
                    "currentVersion", 1,
                    "sourceVersion", 1
            ));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("failed to serialize test snapshot", exception);
        }
    }
}
