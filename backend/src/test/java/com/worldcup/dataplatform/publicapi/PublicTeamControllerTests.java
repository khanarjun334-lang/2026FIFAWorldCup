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
class PublicTeamControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private long snapshotId = 3000L;

    @Test
    void publicTeamDetailDoesNotRequireBearerToken() throws Exception {
        publishTeam(10L, 1L, "Argentina", "Argentina", "Lionel Scaloni", "4-3-3", "PUBLISHED");

        mockMvc.perform(get("/api/public/teams/{teamId}", 10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(10))
                .andExpect(jsonPath("$.data.competitionId").value(1))
                .andExpect(jsonPath("$.data.name").value("Argentina"))
                .andExpect(jsonPath("$.data.country").value("Argentina"))
                .andExpect(jsonPath("$.data.coachName").value("Lionel Scaloni"))
                .andExpect(jsonPath("$.data.formation").value("4-3-3"))
                .andExpect(jsonPath("$.data.publishStatus").value("PUBLISHED"));
    }

    @Test
    void publicTeamDetailReturnsNotFoundForUnpublishedTeam() throws Exception {
        mockMvc.perform(get("/api/public/teams/{teamId}", 404))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void publicTeamSquadReturnsPublishedStartersAndSubstitutes() throws Exception {
        publishTeam(10L, 1L, "Argentina", "Argentina", "Lionel Scaloni", "4-3-3", "PUBLISHED");
        publishTeamSquad(10L, List.of(
                Map.of(
                        "playerId", 100L,
                        "name", "Player A",
                        "position", "Forward",
                        "shirtNumber", 9,
                        "profileScore", 86.5,
                        "roleType", "STARTER"
                ),
                Map.of(
                        "playerId", 101L,
                        "name", "Player B",
                        "position", "Midfielder",
                        "shirtNumber", 18,
                        "profileScore", 78.0,
                        "roleType", "SUBSTITUTE"
                )
        ));

        mockMvc.perform(get("/api/public/teams/{teamId}/squad", 10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.teamId").value(10))
                .andExpect(jsonPath("$.data.formation").value("4-3-3"))
                .andExpect(jsonPath("$.data.starters[0].playerId").value(100))
                .andExpect(jsonPath("$.data.starters[0].name").value("Player A"))
                .andExpect(jsonPath("$.data.starters[0].shirtNumber").value(9))
                .andExpect(jsonPath("$.data.substitutes[0].playerId").value(101))
                .andExpect(jsonPath("$.data.substitutes[0].name").value("Player B"));
    }

    @Test
    void publicTeamSquadReturnsStructuredEmptyWhenSquadIsMissing() throws Exception {
        publishTeam(10L, 1L, "Argentina", "Argentina", "Lionel Scaloni", "4-3-3", "PUBLISHED");

        mockMvc.perform(get("/api/public/teams/{teamId}/squad", 10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.teamId").value(10))
                .andExpect(jsonPath("$.data.formation").value("4-3-3"))
                .andExpect(jsonPath("$.data.starters").isArray())
                .andExpect(jsonPath("$.data.starters").isEmpty())
                .andExpect(jsonPath("$.data.substitutes").isArray())
                .andExpect(jsonPath("$.data.substitutes").isEmpty());
    }

    @Test
    void publicTeamScheduleReturnsPublishedHomeAndAwayMatches() throws Exception {
        publishTeam(10L, 1L, "Argentina", "Argentina", "Lionel Scaloni", "4-3-3", "PUBLISHED");
        publishTeam(11L, 1L, "France", "France", "Didier Deschamps", "4-2-3-1", "PUBLISHED");
        publishTeam(12L, 1L, "Brazil", "Brazil", "Dorival Junior", "4-3-3", "PUBLISHED");
        publishTeam(13L, 1L, "Spain", "Spain", "Luis de la Fuente", "4-3-3", "PUBLISHED");
        publishMatch(1000L, 1L, 10L, 11L, "2026-06-12T19:00:00", "Group Stage", "SCHEDULED");
        publishMatch(1001L, 1L, 12L, 10L, "2026-06-18T20:00:00", "Group Stage", "SCHEDULED");
        publishMatch(1002L, 1L, 12L, 13L, "2026-06-20T20:00:00", "Group Stage", "SCHEDULED");

        mockMvc.perform(get("/api/public/teams/{teamId}/schedule", 10)
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.pageSize").value(10))
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.list[0].matchId").value(1000))
                .andExpect(jsonPath("$.data.list[0].opponentTeamId").value(11))
                .andExpect(jsonPath("$.data.list[0].opponentName").value("France"))
                .andExpect(jsonPath("$.data.list[0].homeAway").value("HOME"))
                .andExpect(jsonPath("$.data.list[1].matchId").value(1001))
                .andExpect(jsonPath("$.data.list[1].opponentTeamId").value(12))
                .andExpect(jsonPath("$.data.list[1].opponentName").value("Brazil"))
                .andExpect(jsonPath("$.data.list[1].homeAway").value("AWAY"));
    }

    @Test
    void publicTeamScheduleReturnsStructuredEmptyWhenMatchesAreMissing() throws Exception {
        publishTeam(10L, 1L, "Argentina", "Argentina", "Lionel Scaloni", "4-3-3", "PUBLISHED");

        mockMvc.perform(get("/api/public/teams/{teamId}/schedule", 10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.list").isArray())
                .andExpect(jsonPath("$.data.list").isEmpty());
    }

    private void publishTeam(
            Long id,
            Long competitionId,
            String name,
            String country,
            String coachName,
            String formation,
            String publishStatus
    ) {
        String entityId = String.valueOf(id);
        publishFact("TEAM", entityId, "competition_id", competitionId);
        publishFact("TEAM", entityId, "name", name);
        publishFact("TEAM", entityId, "country", country);
        publishFact("TEAM", entityId, "coach_name", coachName);
        publishFact("TEAM", entityId, "formation", formation);
        publishFact("TEAM", entityId, "publish_status", publishStatus);
    }

    private void publishTeamSquad(Long teamId, List<Map<String, Object>> squad) {
        publishFact("TEAM", String.valueOf(teamId), "squad", squad);
    }

    private void publishMatch(
            Long id,
            Long competitionId,
            Long homeTeamId,
            Long awayTeamId,
            String matchTime,
            String stageName,
            String status
    ) {
        String entityId = String.valueOf(id);
        publishFact("MATCH", entityId, "competition_id", competitionId);
        publishFact("MATCH", entityId, "home_team_id", homeTeamId);
        publishFact("MATCH", entityId, "away_team_id", awayTeamId);
        publishFact("MATCH", entityId, "match_time", matchTime);
        publishFact("MATCH", entityId, "stage_name", stageName);
        publishFact("MATCH", entityId, "status", status);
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
