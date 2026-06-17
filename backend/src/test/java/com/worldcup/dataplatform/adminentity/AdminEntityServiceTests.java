package com.worldcup.dataplatform.adminentity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.adminentity.dto.AdminEntityQuery;
import com.worldcup.dataplatform.adminentity.dto.AdminEntityResponse;
import com.worldcup.dataplatform.adminentity.dto.AdminEntityUpsertRequest;
import com.worldcup.dataplatform.adminentity.service.AdminEntityService;
import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import java.math.BigDecimal;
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
class AdminEntityServiceTests {

    @Autowired
    private AdminEntityService adminEntityService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final FactMutationContext context = new FactMutationContext(
            "admin",
            "req-admin-entity-1",
            "trace-admin-entity-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void createsCompetitionDraftFactsAndReturnsTypedDetail() {
        AdminEntityResponse created = adminEntityService.create(
                "competition",
                new AdminEntityUpsertRequest(
                        "1",
                        Map.of(
                                "name", "FIFA World Cup 2026",
                                "season", "2026",
                                "status", "ACTIVE"
                        ),
                        "hash-admin-competition-1",
                        new BigDecimal("0.93"),
                        "Admin competition draft"
                ),
                context
        );

        assertThat(created.entityType()).isEqualTo("COMPETITION");
        assertThat(created.entityId()).isEqualTo("1");
        assertThat(created.displayName()).isEqualTo("FIFA World Cup 2026");
        assertThat(created.reviewState()).isEqualTo("PENDING");
        assertThat(created.publishState()).isEqualTo("DRAFT");
        assertThat(created.fields()).containsEntry("name", "FIFA World Cup 2026")
                .containsEntry("season", "2026")
                .containsEntry("status", "ACTIVE");
        assertThat(created.facts()).hasSize(3);
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "fact:create",
                "fact",
                null,
                1,
                10
        )).total()).isEqualTo(3);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM competitions WHERE id = 1",
                Long.class
        )).isZero();
    }

    @Test
    void updatesPlayerByAppendingDraftFactsAndKeepsLatestFieldValue() {
        adminEntityService.create(
                "player",
                new AdminEntityUpsertRequest(
                        "100",
                        Map.of("name", "Lionel Messi", "current_club", "Paris Saint-Germain"),
                        "hash-admin-player-1",
                        new BigDecimal("0.90"),
                        "Initial player draft"
                ),
                context
        );

        AdminEntityResponse updated = adminEntityService.update(
                "player",
                "100",
                new AdminEntityUpsertRequest(
                        null,
                        Map.of("current_club", "Inter Miami", "injury_status", "HEALTHY"),
                        "hash-admin-player-2",
                        new BigDecimal("0.94"),
                        "Player affiliation update"
                ),
                context
        );

        assertThat(updated.fields()).containsEntry("name", "Lionel Messi")
                .containsEntry("current_club", "Inter Miami")
                .containsEntry("injury_status", "HEALTHY");
        assertThat(updated.facts()).extracting("factKey")
                .contains("name", "current_club", "injury_status");
        assertThat(updated.reviewState()).isEqualTo("PENDING");
        assertThat(updated.publishState()).isEqualTo("DRAFT");
    }

    @Test
    void listsEntitiesGroupedByEntityIdAndKeyword() {
        adminEntityService.create(
                "team",
                new AdminEntityUpsertRequest(
                        "10",
                        Map.of("name", "Argentina", "country", "Argentina"),
                        "hash-admin-team-1",
                        new BigDecimal("0.91"),
                        "Argentina team draft"
                ),
                context
        );
        adminEntityService.create(
                "team",
                new AdminEntityUpsertRequest(
                        "11",
                        Map.of("name", "France", "country", "France"),
                        "hash-admin-team-2",
                        new BigDecimal("0.91"),
                        "France team draft"
                ),
                context
        );

        PageResult<AdminEntityResponse> page = adminEntityService.findPage(new AdminEntityQuery(
                "team",
                "arg",
                1,
                10
        ));

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).hasSize(1);
        assertThat(page.list().getFirst().entityType()).isEqualTo("TEAM");
        assertThat(page.list().getFirst().entityId()).isEqualTo("10");
        assertThat(page.list().getFirst().displayName()).isEqualTo("Argentina");
    }

    @Test
    void rejectsUnsupportedEntityField() {
        assertThatThrownBy(() -> adminEntityService.create(
                "match",
                new AdminEntityUpsertRequest(
                        "900",
                        Map.of("unsupported", "bad"),
                        "hash-admin-match-1",
                        new BigDecimal("0.90"),
                        "Invalid match draft"
                ),
                context
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.BAD_REQUEST);
    }
}
