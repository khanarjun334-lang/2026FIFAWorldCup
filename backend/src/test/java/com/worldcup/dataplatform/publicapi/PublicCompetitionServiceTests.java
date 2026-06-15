package com.worldcup.dataplatform.publicapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.publicapi.dto.PublicCompetitionQuery;
import com.worldcup.dataplatform.publicapi.dto.PublicCompetitionResponse;
import com.worldcup.dataplatform.publicapi.service.PublicCompetitionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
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
class PublicCompetitionServiceTests {

    @Autowired
    private PublicCompetitionService publicCompetitionService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private long snapshotId = 1000L;

    @Test
    void listsPublishedCompetitionsByTypeStatusAndSeason() {
        insertCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", null);
        insertCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT", null);
        insertCompetition(3L, "2026 Continental Cup", "CONTINENTAL", "2026", "Brazil", "ACTIVE", null);
        insertCompetition(4L, "Deleted World Cup", "WORLD_CUP", "2026", "Nowhere", "ACTIVE", LocalDateTime.now());
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE");
        publishCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT");
        publishCompetition(3L, "2026 Continental Cup", "CONTINENTAL", "2026", "Brazil", "ACTIVE");

        PageResult<PublicCompetitionResponse> page = publicCompetitionService.findPage(
                new PublicCompetitionQuery(" WORLD_CUP ", "ACTIVE", "2026", 1, 10)
        );

        assertThat(page.page()).isEqualTo(1);
        assertThat(page.pageSize()).isEqualTo(10);
        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(PublicCompetitionResponse::name)
                .containsExactly("2026 FIFA World Cup");
    }

    @Test
    void defaultListOnlyReturnsPublishedCompetitions() {
        insertCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", null);
        insertCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT", null);
        insertCompetition(3L, "Unpublished Active Cup", "WORLD_CUP", "2026", "Nowhere", "ACTIVE", null);
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE");
        publishCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT");

        PageResult<PublicCompetitionResponse> page = publicCompetitionService.findPage(
                new PublicCompetitionQuery(null, null, null, 1, 10)
        );

        assertThat(page.total()).isEqualTo(2);
        assertThat(page.list()).extracting(PublicCompetitionResponse::name)
                .containsExactly("2030 FIFA World Cup", "2026 FIFA World Cup");
    }

    @Test
    void explicitDraftStatusFiltersPublishedCompetitionStatus() {
        insertCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", null);
        insertCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT", null);
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE");
        publishCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "DRAFT");

        PageResult<PublicCompetitionResponse> page = publicCompetitionService.findPage(
                new PublicCompetitionQuery("WORLD_CUP", "DRAFT", null, 1, 10)
        );

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(PublicCompetitionResponse::name)
                .containsExactly("2030 FIFA World Cup");
    }

    @Test
    void findsCompetitionDetailWithParsedStageConfig() {
        insertCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE", null);
        publishCompetition(1L, "2026 FIFA World Cup", "WORLD_CUP", "2026", "USA/CAN/MEX", "ACTIVE");

        PublicCompetitionResponse response = publicCompetitionService.findById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("2026 FIFA World Cup");
        assertThat(response.hostRegion()).isEqualTo("USA/CAN/MEX");
        assertThat(response.stageConfig()).isInstanceOf(List.class);
        assertThat((List<?>) response.stageConfig()).hasSize(2);
    }

    @Test
    void findByIdRejectsInvalidCompetitionId() {
        assertThatThrownBy(() -> publicCompetitionService.findById(0L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.BAD_REQUEST);
    }

    @Test
    void findByIdReturnsNotFoundForUnpublishedCompetition() {
        insertCompetition(2L, "2030 FIFA World Cup", "WORLD_CUP", "2030", "MAR/ESP/POR", "ACTIVE", null);

        assertThatThrownBy(() -> publicCompetitionService.findById(2L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    @Test
    void findByIdReturnsNotFoundForMissingCompetition() {
        assertThatThrownBy(() -> publicCompetitionService.findById(404L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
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
                "Competition seeded by public competition service test",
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
}
