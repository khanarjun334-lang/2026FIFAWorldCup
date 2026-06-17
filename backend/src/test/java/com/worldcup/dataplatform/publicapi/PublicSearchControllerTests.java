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
class PublicSearchControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private long snapshotId = 5000L;

    @Test
    void publicSearchReturnsStableEmptyResultForShortKeyword() throws Exception {
        mockMvc.perform(get("/api/public/search")
                        .param("q", "a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list").isArray())
                .andExpect(jsonPath("$.data.list").isEmpty());
    }

    @Test
    void publicSearchReturnsOnlyPublishedEntitiesWithTypeFilter() throws Exception {
        insertUnpublishedCompetition(90L, "Argentina Draft Cup");
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026");
        publishTeam(10L, "Argentina", "Argentina");
        publishTeam(11L, "France", "France");
        publishPlayer(100L, "Lionel Messi", "Forward", "Inter Miami");
        publishMatch(1000L, 1L, 10L, 11L, "2026-06-12T19:00:00", "Argentina vs France", "Group Stage", "SCHEDULED");

        mockMvc.perform(get("/api/public/search")
                        .param("q", "arg")
                        .param("types", "team,match"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].type").value("MATCH"))
                .andExpect(jsonPath("$.data.list[0].id").value(1000))
                .andExpect(jsonPath("$.data.list[0].targetUrl").value("/matches/1000"))
                .andExpect(jsonPath("$.data.list[1].type").value("TEAM"))
                .andExpect(jsonPath("$.data.list[1].id").value(10))
                .andExpect(jsonPath("$.data.list[1].title").value("Argentina"))
                .andExpect(jsonPath("$.data.list[1].targetUrl").value("/teams/10"))
                .andExpect(jsonPath("$.data.list[2]").doesNotExist());
    }

    @Test
    void publicSearchFindsCompetitionsTeamsPlayersAndMatchesWhenTypesAreOmitted() throws Exception {
        publishCompetition(1L, "Argentina Invitational", "WORLD_CUP", "2026");
        publishTeam(10L, "Argentina", "Argentina");
        publishTeam(11L, "France", "France");
        publishPlayer(100L, "Argentina Forward", "Forward", "Club A");
        publishMatch(1000L, 1L, 10L, 11L, "2026-06-12T19:00:00", "Argentina vs France", "Group Stage", "SCHEDULED");

        mockMvc.perform(get("/api/public/search")
                        .param("q", "argentina"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].type").value("COMPETITION"))
                .andExpect(jsonPath("$.data.list[0].targetUrl").value("/competitions/1"))
                .andExpect(jsonPath("$.data.list[1].type").value("MATCH"))
                .andExpect(jsonPath("$.data.list[1].targetUrl").value("/matches/1000"))
                .andExpect(jsonPath("$.data.list[2].type").value("PLAYER"))
                .andExpect(jsonPath("$.data.list[2].targetUrl").value("/players/100"))
                .andExpect(jsonPath("$.data.list[3].type").value("TEAM"))
                .andExpect(jsonPath("$.data.list[3].targetUrl").value("/teams/10"));
    }

    private void insertUnpublishedCompetition(Long id, String name) {
        jdbcTemplate.update("""
                INSERT INTO competitions (
                    id,
                    name,
                    type,
                    season,
                    host_region,
                    status,
                    stage_config,
                    description,
                    created_at,
                    updated_at,
                    deleted_at
                ) VALUES (?, ?, 'WORLD_CUP', '2026', 'Nowhere', 'ACTIVE', '[]', 'unpublished search fixture', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL)
                """, id, name);
    }

    private void publishCompetition(Long id, String name, String type, String season) {
        String entityId = String.valueOf(id);
        publishFact("COMPETITION", entityId, "name", name);
        publishFact("COMPETITION", entityId, "type", type);
        publishFact("COMPETITION", entityId, "season", season);
    }

    private void publishTeam(Long id, String name, String country) {
        String entityId = String.valueOf(id);
        publishFact("TEAM", entityId, "name", name);
        publishFact("TEAM", entityId, "country", country);
    }

    private void publishPlayer(Long id, String name, String position, String currentClub) {
        String entityId = String.valueOf(id);
        publishFact("PLAYER", entityId, "name", name);
        publishFact("PLAYER", entityId, "position", position);
        publishFact("PLAYER", entityId, "current_club", currentClub);
    }

    private void publishMatch(
            Long id,
            Long competitionId,
            Long homeTeamId,
            Long awayTeamId,
            String matchTime,
            String title,
            String stageName,
            String status
    ) {
        String entityId = String.valueOf(id);
        publishFact("MATCH", entityId, "competition_id", competitionId);
        publishFact("MATCH", entityId, "home_team_id", homeTeamId);
        publishFact("MATCH", entityId, "away_team_id", awayTeamId);
        publishFact("MATCH", entityId, "match_time", matchTime);
        publishFact("MATCH", entityId, "title", title);
        publishFact("MATCH", entityId, "stage_name", stageName);
        publishFact("MATCH", entityId, "status", status);
        publishFact("MATCH", entityId, "key_events", List.of());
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
