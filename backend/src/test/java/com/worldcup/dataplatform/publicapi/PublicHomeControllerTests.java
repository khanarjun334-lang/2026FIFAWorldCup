package com.worldcup.dataplatform.publicapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class PublicHomeControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private long snapshotId = 9000L;

    @Test
    void publicHomeOverviewAggregatesPublishedCardsWithoutAuthentication() throws Exception {
        insertUnpublishedCompetition(99L, "Draft Cup");
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", true);
        publishCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT", true);
        publishCompetition(99L, "Draft Cup", "WORLD_CUP", "2026", "Nowhere", "ACTIVE", false);
        publishTeam(10L, "Argentina", "Argentina");
        publishTeam(11L, "France", "France");
        publishPlayer(100L, "Lionel Messi", "Forward", "Inter Miami");
        publishMatch(1000L, 1L, 10L, 11L, "2026-06-12T19:00:00", "Group A", "SCHEDULED", "MetLife Stadium");
        publishMatch(1001L, 1L, 11L, 10L, "2026-06-14T19:00:00", "Group A", "FINISHED", "MetLife Stadium");

        mockMvc.perform(get("/api/public/home/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.metrics[0].key").value("competitions"))
                .andExpect(jsonPath("$.data.metrics[0].value").value(2))
                .andExpect(jsonPath("$.data.metrics[1].key").value("teams"))
                .andExpect(jsonPath("$.data.metrics[1].value").value(2))
                .andExpect(jsonPath("$.data.metrics[2].key").value("players"))
                .andExpect(jsonPath("$.data.metrics[2].value").value(1))
                .andExpect(jsonPath("$.data.metrics[3].key").value("upcomingMatches"))
                .andExpect(jsonPath("$.data.metrics[3].value").value(1))
                .andExpect(jsonPath("$.data.competitions[0].id").value(2))
                .andExpect(jsonPath("$.data.competitions[0].name").value("2030 FIFA World Cup"))
                .andExpect(jsonPath("$.data.competitions[1].id").value(1))
                .andExpect(jsonPath("$.data.competitions[2]").doesNotExist())
                .andExpect(jsonPath("$.data.featuredMatches[0].id").value(1000))
                .andExpect(jsonPath("$.data.featuredMatches[0].homeTeamName").value("Argentina"))
                .andExpect(jsonPath("$.data.featuredMatches[0].awayTeamName").value("France"))
                .andExpect(jsonPath("$.data.featuredMatches[0].status").value("SCHEDULED"))
                .andExpect(jsonPath("$.data.featuredMatches[1]").doesNotExist())
                .andExpect(jsonPath("$.data.searchSuggestions[0].type").value("COMPETITION"))
                .andExpect(jsonPath("$.data.searchSuggestions[0].targetUrl").value("/competitions/2"))
                .andExpect(jsonPath("$.data.searchSuggestions[1].type").value("MATCH"))
                .andExpect(jsonPath("$.data.searchSuggestions[1].targetUrl").value("/matches/1000"))
                .andExpect(jsonPath("$.data.searchSuggestions[2].type").value("PLAYER"))
                .andExpect(jsonPath("$.data.searchSuggestions[2].targetUrl").value("/players/100"))
                .andExpect(jsonPath("$.data.searchSuggestions[3].type").value("TEAM"))
                .andExpect(jsonPath("$.data.searchSuggestions[3].targetUrl").value("/teams/10"))
                .andExpect(jsonPath("$.data.searchSuggestions[?(@.id == 99)]").isEmpty());
    }

    @Test
    void publicHomeOverviewReturnsStructuredEmptyState() throws Exception {
        mockMvc.perform(get("/api/public/home/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.metrics[0].value").value(0))
                .andExpect(jsonPath("$.data.metrics[1].value").value(0))
                .andExpect(jsonPath("$.data.metrics[2].value").value(0))
                .andExpect(jsonPath("$.data.metrics[3].value").value(0))
                .andExpect(jsonPath("$.data.competitions").isEmpty())
                .andExpect(jsonPath("$.data.featuredMatches").isEmpty())
                .andExpect(jsonPath("$.data.searchSuggestions").isEmpty());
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
                ) VALUES (?, ?, 'WORLD_CUP', '2026', 'Nowhere', 'ACTIVE', '[]', 'unpublished home fixture', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL)
                """, id, name);
    }

    private void publishCompetition(
            Long id,
            String name,
            String type,
            String season,
            String hostRegion,
            String status,
            boolean current
    ) {
        String entityId = String.valueOf(id);
        publishFact("COMPETITION", entityId, "name", name, current);
        publishFact("COMPETITION", entityId, "type", type, current);
        publishFact("COMPETITION", entityId, "season", season, current);
        publishFact("COMPETITION", entityId, "host_region", hostRegion, current);
        publishFact("COMPETITION", entityId, "status", status, current);
    }

    private void publishTeam(Long id, String name, String country) {
        String entityId = String.valueOf(id);
        publishFact("TEAM", entityId, "name", name, true);
        publishFact("TEAM", entityId, "country", country, true);
    }

    private void publishPlayer(Long id, String name, String position, String currentClub) {
        String entityId = String.valueOf(id);
        publishFact("PLAYER", entityId, "name", name, true);
        publishFact("PLAYER", entityId, "position", position, true);
        publishFact("PLAYER", entityId, "current_club", currentClub, true);
    }

    private void publishMatch(
            Long id,
            Long competitionId,
            Long homeTeamId,
            Long awayTeamId,
            String matchTime,
            String stageName,
            String status,
            String venue
    ) {
        String entityId = String.valueOf(id);
        publishFact("MATCH", entityId, "competition_id", competitionId, true);
        publishFact("MATCH", entityId, "home_team_id", homeTeamId, true);
        publishFact("MATCH", entityId, "away_team_id", awayTeamId, true);
        publishFact("MATCH", entityId, "match_time", matchTime, true);
        publishFact("MATCH", entityId, "stage_name", stageName, true);
        publishFact("MATCH", entityId, "status", status, true);
        publishFact("MATCH", entityId, "venue", venue, true);
    }

    private void publishFact(String entityType, String entityId, String factKey, Object value, boolean current) {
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
                ) VALUES (?, ?, ?, ?, ?, ?, ?, NULL, 1, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """,
                id,
                "PUB-" + entityType + "-" + entityId,
                entityType,
                entityId,
                factKey,
                snapshotPayload(entityType, entityId, factKey, value),
                "hash-" + entityType + "-" + entityId + "-" + factKey + "-" + id,
                current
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
