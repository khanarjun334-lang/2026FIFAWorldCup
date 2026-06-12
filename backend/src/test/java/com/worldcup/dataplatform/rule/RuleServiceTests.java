package com.worldcup.dataplatform.rule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.rule.dto.RuleCreateRequest;
import com.worldcup.dataplatform.rule.dto.RuleMutationContext;
import com.worldcup.dataplatform.rule.dto.RuleQuery;
import com.worldcup.dataplatform.rule.dto.RuleResponse;
import com.worldcup.dataplatform.rule.dto.RuleUpdateRequest;
import com.worldcup.dataplatform.rule.service.RuleService;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class RuleServiceTests {

    @Autowired
    private RuleService ruleService;

    @Autowired
    private AuditLogService auditLogService;

    private final RuleMutationContext context = new RuleMutationContext(
            "admin",
            "req-1",
            "trace-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void createsRuleAndWritesAuditLog() {
        RuleResponse created = ruleService.create(new RuleCreateRequest(
                "CONFLICT_WEIGHT_DEFAULT",
                "Default conflict weight",
                "CONFLICT",
                Map.of("field", "currentClub", "weight", 0.8),
                true
        ), context);

        RuleResponse found = ruleService.findById(created.id());

        assertThat(found.ruleCode()).isEqualTo("CONFLICT_WEIGHT_DEFAULT");
        assertThat(found.ruleName()).isEqualTo("Default conflict weight");
        assertThat(found.ruleType()).isEqualTo("CONFLICT");
        assertThat(found.ruleConfig().toString()).contains("currentClub");
        assertThat(found.version()).isEqualTo(1);
        assertThat(found.enabled()).isTrue();
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "rule:create",
                "rule",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void rejectsDuplicateRuleCode() {
        ruleService.create(defaultCreateRequest("CONFLICT_WEIGHT_DEFAULT"), context);

        assertThatThrownBy(() -> ruleService.create(defaultCreateRequest("CONFLICT_WEIGHT_DEFAULT"), context))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CONFLICT);
    }

    @Test
    void updatesRuleAndIncrementsVersionWithAudit() {
        RuleResponse created = ruleService.create(defaultCreateRequest("CONFLICT_WEIGHT_DEFAULT"), context);

        RuleResponse updated = ruleService.update(created.id(), new RuleUpdateRequest(
                "Strict conflict weight",
                "CONFLICT",
                Map.of("field", "currentClub", "weight", 0.95, "threshold", 0.9),
                true
        ), context);

        assertThat(updated.ruleCode()).isEqualTo("CONFLICT_WEIGHT_DEFAULT");
        assertThat(updated.ruleName()).isEqualTo("Strict conflict weight");
        assertThat(updated.version()).isEqualTo(2);
        assertThat(updated.ruleConfig().toString()).contains("threshold");
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "rule:update",
                "rule",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void disablesRuleAndRecordsAudit() {
        RuleResponse created = ruleService.create(defaultCreateRequest("CONFLICT_WEIGHT_DEFAULT"), context);

        RuleResponse disabled = ruleService.setEnabled(created.id(), false, context);

        assertThat(disabled.enabled()).isFalse();
        assertThat(disabled.version()).isEqualTo(2);
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "rule:disable",
                "rule",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void listsRulesByTypeEnabledAndKeyword() {
        ruleService.create(defaultCreateRequest("CONFLICT_WEIGHT_DEFAULT"), context);
        ruleService.create(new RuleCreateRequest(
                "PUBLISH_ADMISSION_DEFAULT",
                "Publish admission",
                "PUBLISH",
                Map.of("requiredApprovals", 2),
                true
        ), context);

        PageResult<RuleResponse> page = ruleService.findPage(new RuleQuery(
                "CONFLICT",
                true,
                "weight",
                1,
                10
        ));

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(RuleResponse::ruleCode).containsExactly("CONFLICT_WEIGHT_DEFAULT");
    }

    @Test
    void missingRuleReturnsNotFound() {
        assertThatThrownBy(() -> ruleService.update(404L, new RuleUpdateRequest(
                "Missing rule",
                "CONFLICT",
                Map.of("field", "missing"),
                true
        ), context))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    private RuleCreateRequest defaultCreateRequest(String ruleCode) {
        return new RuleCreateRequest(
                ruleCode,
                "Default conflict weight",
                "CONFLICT",
                Map.of("field", "currentClub", "weight", 0.8),
                true
        );
    }
}
