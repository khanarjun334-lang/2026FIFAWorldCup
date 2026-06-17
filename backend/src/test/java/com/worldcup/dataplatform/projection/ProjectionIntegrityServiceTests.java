package com.worldcup.dataplatform.projection;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.projection.dto.ProjectionIntegrityResponse;
import com.worldcup.dataplatform.projection.service.ProjectionIntegrityService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class ProjectionIntegrityServiceTests {

    @Autowired
    private ProjectionIntegrityService projectionIntegrityService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private long snapshotId = 7000L;

    @Test
    void returnsNoIssuesWhenPublicProjectionReferencesAreComplete() {
        publishCompetition(1L);
        publishPlayer(100L, "Inter Miami", 82000000L);
        publishTeam(10L, List.of(Map.of("playerId", 100L, "roleType", "STARTER")));
        publishTeam(11L, List.of());
        publishMatch(900L, 1L, 10L, 11L, "2026-06-12T19:00:00");

        ProjectionIntegrityResponse response = projectionIntegrityService.checkPublicProjections();

        assertThat(response.checkedAt()).isNotNull();
        assertThat(response.issueCount()).isZero();
        assertThat(response.issues()).isEmpty();
    }

    @Test
    void reportsMissingFieldsAndInvalidReferencesWithSourceBatch() {
        publishCompetition(1L);
        publishFact("PLAYER", "100", "name", "Lionel Messi");
        publishTeam(10L, List.of(
                Map.of("playerId", 100L, "roleType", "STARTER"),
                Map.of("playerId", 999L, "roleType", "SUBSTITUTE")
        ));
        publishTeam(11L, List.of());
        publishMatch(900L, 1L, 10L, 99L, "2026-06-12T19:00:00");
        publishFact("MATCH", "901", "competition_id", 1L);
        publishFact("MATCH", "901", "home_team_id", 10L);
        publishFact("MATCH", "901", "away_team_id", 11L);

        ProjectionIntegrityResponse response = projectionIntegrityService.checkPublicProjections();

        assertThat(response.issueCount()).isEqualTo(5);
        assertThat(response.issues()).anySatisfy(issue -> {
            assertThat(issue.entityType()).isEqualTo("PLAYER");
            assertThat(issue.entityId()).isEqualTo("100");
            assertThat(issue.field()).isEqualTo("current_club");
            assertThat(issue.publicationBatchId()).isEqualTo("PUB-PLAYER-100");
        });
        assertThat(response.issues()).anySatisfy(issue -> {
            assertThat(issue.entityType()).isEqualTo("PLAYER");
            assertThat(issue.entityId()).isEqualTo("100");
            assertThat(issue.field()).isEqualTo("market_value");
            assertThat(issue.publicationBatchId()).isEqualTo("PUB-PLAYER-100");
        });
        assertThat(response.issues()).anySatisfy(issue -> {
            assertThat(issue.entityType()).isEqualTo("TEAM");
            assertThat(issue.entityId()).isEqualTo("10");
            assertThat(issue.field()).isEqualTo("squad.playerId");
            assertThat(issue.referencedEntityType()).isEqualTo("PLAYER");
            assertThat(issue.referencedEntityId()).isEqualTo("999");
            assertThat(issue.publicationBatchId()).isEqualTo("PUB-TEAM-10");
        });
        assertThat(response.issues()).anySatisfy(issue -> {
            assertThat(issue.entityType()).isEqualTo("MATCH");
            assertThat(issue.entityId()).isEqualTo("900");
            assertThat(issue.field()).isEqualTo("away_team_id");
            assertThat(issue.referencedEntityType()).isEqualTo("TEAM");
            assertThat(issue.referencedEntityId()).isEqualTo("99");
            assertThat(issue.publicationBatchId()).isEqualTo("PUB-MATCH-900");
        });
        assertThat(response.issues()).anySatisfy(issue -> {
            assertThat(issue.entityType()).isEqualTo("MATCH");
            assertThat(issue.entityId()).isEqualTo("901");
            assertThat(issue.field()).isEqualTo("match_time");
            assertThat(issue.publicationBatchId()).isEqualTo("PUB-MATCH-901");
        });
    }

    private void publishCompetition(Long id) {
        publishFact("COMPETITION", String.valueOf(id), "name", "FIFA World Cup 2026");
    }

    private void publishPlayer(Long id, String currentClub, Long marketValue) {
        String entityId = String.valueOf(id);
        publishFact("PLAYER", entityId, "name", "Player " + id);
        publishFact("PLAYER", entityId, "current_club", currentClub);
        publishFact("PLAYER", entityId, "market_value", marketValue);
    }

    private void publishTeam(Long id, List<Map<String, Object>> squad) {
        String entityId = String.valueOf(id);
        publishFact("TEAM", entityId, "name", "Team " + id);
        publishFact("TEAM", entityId, "squad", squad);
    }

    private void publishMatch(Long id, Long competitionId, Long homeTeamId, Long awayTeamId, String matchTime) {
        String entityId = String.valueOf(id);
        publishFact("MATCH", entityId, "competition_id", competitionId);
        publishFact("MATCH", entityId, "home_team_id", homeTeamId);
        publishFact("MATCH", entityId, "away_team_id", awayTeamId);
        publishFact("MATCH", entityId, "match_time", matchTime);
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
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """,
                id,
                "PUB-" + entityType + "-" + entityId,
                entityType,
                entityId,
                factKey,
                snapshotPayload(entityType, entityId, factKey, value),
                "hash-" + id,
                id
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
