package com.worldcup.dataplatform.publicapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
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
class PublicCompetitionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private long snapshotId = 2000L;

    @Test
    void publicCompetitionListDoesNotRequireBearerToken() throws Exception {
        insertCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", null);
        insertCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT", null);
        insertCompetition(3L, "2026 Continental Cup", "CONTINENTAL", "2026", "Brazil", "ACTIVE", null);
        insertCompetition(4L, "Deleted World Cup", "WORLD_CUP", "2026", "Nowhere", "ACTIVE", LocalDateTime.now());
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE");
        publishCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT");
        publishCompetition(3L, "2026 Continental Cup", "CONTINENTAL", "2026", "Brazil", "ACTIVE");

        mockMvc.perform(get("/api/public/competitions")
                        .param("type", "WORLD_CUP")
                        .param("status", "ACTIVE")
                        .param("season", "2026")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.pageSize").value(10))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].id").value(1))
                .andExpect(jsonPath("$.data.list[0].name").value("2026 FIFA World Cup"))
                .andExpect(jsonPath("$.data.list[0].type").value("WORLD_CUP"))
                .andExpect(jsonPath("$.data.list[0].season").value("2026"))
                .andExpect(jsonPath("$.data.list[0].status").value("ACTIVE"));
    }

    @Test
    void publicCompetitionListDefaultsToPublishedCompetitionsOnly() throws Exception {
        insertCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", null);
        insertCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT", null);
        insertCompetition(3L, "Unpublished Active Cup", "WORLD_CUP", "2026", "Nowhere", "ACTIVE", null);
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE");
        publishCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT");

        mockMvc.perform(get("/api/public/competitions")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.list[0].name").value("2030 FIFA World Cup"))
                .andExpect(jsonPath("$.data.list[0].status").value("DRAFT"))
                .andExpect(jsonPath("$.data.list[1].name").value("2026 FIFA World Cup"))
                .andExpect(jsonPath("$.data.list[1].status").value("ACTIVE"));
    }

    @Test
    void publicCompetitionListTreatsStatusAsPublishedBusinessStatusFilter() throws Exception {
        insertCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", null);
        insertCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT", null);
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE");
        publishCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT");

        mockMvc.perform(get("/api/public/competitions")
                        .param("status", "DRAFT")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].name").value("2030 FIFA World Cup"))
                .andExpect(jsonPath("$.data.list[0].status").value("DRAFT"));
    }

    @Test
    void publicCompetitionDetailReturnsParsedStageConfig() throws Exception {
        insertCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", null);
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE");

        mockMvc.perform(get("/api/public/competitions/{competitionId}", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("2026 FIFA World Cup"))
                .andExpect(jsonPath("$.data.hostRegion").value("USA/CAN/MEX"))
                .andExpect(jsonPath("$.data.stageConfig[0].name").value("Group Stage"))
                .andExpect(jsonPath("$.data.stageConfig[1].name").value("Knockout Stage"));
    }

    @Test
    void publicCompetitionMatchesReturnPublishedMatchesForCompetition() throws Exception {
        insertCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", null);
        insertCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "ACTIVE", null);
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE");
        publishCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "ACTIVE");
        publishMatch(10L, 1L, 101L, 102L, "2026-06-12T19:00:00", "Group Stage", "SCHEDULED", "MetLife Stadium", null);
        publishMatch(11L, 2L, 201L, 202L, "2030-06-14T20:00:00", "Group Stage", "SCHEDULED", "Madrid", null);

        mockMvc.perform(get("/api/public/competitions/{competitionId}/matches", 1)
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].id").value(10))
                .andExpect(jsonPath("$.data.list[0].competitionId").value(1))
                .andExpect(jsonPath("$.data.list[0].homeTeamId").value(101))
                .andExpect(jsonPath("$.data.list[0].awayTeamId").value(102))
                .andExpect(jsonPath("$.data.list[0].matchTime").value("2026-06-12T19:00:00"))
                .andExpect(jsonPath("$.data.list[0].stageName").value("Group Stage"))
                .andExpect(jsonPath("$.data.list[0].status").value("SCHEDULED"))
                .andExpect(jsonPath("$.data.list[0].venue").value("MetLife Stadium"));
    }

    @Test
    void publicCompetitionMatchesFilterPublishedBusinessStatus() throws Exception {
        insertCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", null);
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE");
        publishMatch(10L, 1L, 101L, 102L, "2026-06-12T19:00:00", "Group Stage", "SCHEDULED", "MetLife Stadium", null);
        publishMatch(13L, 1L, 103L, 104L, "2026-06-13T19:00:00", "Group Stage", "FINISHED", "AT&T Stadium", "2-1");

        mockMvc.perform(get("/api/public/competitions/{competitionId}/matches", 1)
                        .param("status", "FINISHED")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].id").value(13))
                .andExpect(jsonPath("$.data.list[0].status").value("FINISHED"))
                .andExpect(jsonPath("$.data.list[0].score").value("2-1"));
    }

    @Test
    void publicCompetitionMatchesReturnNotFoundForUnpublishedCompetition() throws Exception {
        insertCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "ACTIVE", null);
        publishMatch(20L, 2L, 201L, 202L, "2030-06-14T20:00:00", "Group Stage", "SCHEDULED", "Madrid", null);

        mockMvc.perform(get("/api/public/competitions/{competitionId}/matches", 2))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void publicCompetitionDetailReturnsNotFoundForUnpublishedCompetition() throws Exception {
        insertCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "ACTIVE", null);

        mockMvc.perform(get("/api/public/competitions/{competitionId}", 2))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void publicCompetitionDetailRejectsInvalidCompetitionId() throws Exception {
        mockMvc.perform(get("/api/public/competitions/{competitionId}", 0))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void publicCompetitionDetailReturnsNotFoundForMissingCompetition() throws Exception {
        mockMvc.perform(get("/api/public/competitions/{competitionId}", 404))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    private void insertCompetition(
            Long id,
            String name,
            String type,
            String season,
            String hostRegion,
            String status,
            LocalDateTime deletedAt
    ) {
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
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, ?)
                """,
                id,
                name,
                type,
                season,
                hostRegion,
                status,
                "[{\"name\":\"Group Stage\"},{\"name\":\"Knockout Stage\"}]",
                "Competition seeded by public competition controller test",
                deletedAt
        );
    }

    private void publishCompetition(
            Long id,
            String name,
            String type,
            String season,
            String hostRegion,
            String status
    ) {
        publishCompetitionFact(String.valueOf(id), "name", name);
        publishCompetitionFact(String.valueOf(id), "type", type);
        publishCompetitionFact(String.valueOf(id), "season", season);
        publishCompetitionFact(String.valueOf(id), "host_region", hostRegion);
        publishCompetitionFact(String.valueOf(id), "status", status);
        publishCompetitionFact(String.valueOf(id), "stage_config", List.of(
                Map.of("name", "Group Stage"),
                Map.of("name", "Knockout Stage")
        ));
    }

    private void publishMatch(
            Long id,
            Long competitionId,
            Long homeTeamId,
            Long awayTeamId,
            String matchTime,
            String stageName,
            String status,
            String venue,
            String score
    ) {
        String entityId = String.valueOf(id);
        publishMatchFact(entityId, "competition_id", competitionId);
        publishMatchFact(entityId, "home_team_id", homeTeamId);
        publishMatchFact(entityId, "away_team_id", awayTeamId);
        publishMatchFact(entityId, "match_time", matchTime);
        publishMatchFact(entityId, "stage_name", stageName);
        publishMatchFact(entityId, "status", status);
        publishMatchFact(entityId, "venue", venue);
        if (score != null) {
            publishMatchFact(entityId, "score", score);
        }
    }

    private void publishCompetitionFact(String entityId, String factKey, Object value) {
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
                "PUB-COMPETITION-" + entityId,
                "COMPETITION",
                entityId,
                factKey,
                snapshotPayload(entityId, factKey, value),
                "hash-competition-" + entityId + "-" + factKey
        );
    }

    private void publishMatchFact(String entityId, String factKey, Object value) {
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
                "PUB-MATCH-" + entityId,
                "MATCH",
                entityId,
                factKey,
                matchSnapshotPayload(entityId, factKey, value),
                "hash-match-" + entityId + "-" + factKey
        );
    }

    private String snapshotPayload(String entityId, String factKey, Object value) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "publicationBatchId", "PUB-COMPETITION-" + entityId,
                    "entityType", "COMPETITION",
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

    private String matchSnapshotPayload(String entityId, String factKey, Object value) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "publicationBatchId", "PUB-MATCH-" + entityId,
                    "entityType", "MATCH",
                    "entityId", entityId,
                    "factKey", factKey,
                    "valueType", "OBJECT",
                    "valueJson", Map.of("value", value),
                    "publishState", "PUBLISHED",
                    "currentVersion", 1,
                    "sourceVersion", 1
            ));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("failed to serialize test match snapshot", exception);
        }
    }
}
