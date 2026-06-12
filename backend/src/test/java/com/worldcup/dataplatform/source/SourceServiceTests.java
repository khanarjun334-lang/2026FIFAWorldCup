package com.worldcup.dataplatform.source;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.source.dto.SourceCreateRequest;
import com.worldcup.dataplatform.source.dto.SourceMutationContext;
import com.worldcup.dataplatform.source.dto.SourceQuery;
import com.worldcup.dataplatform.source.dto.SourceResponse;
import com.worldcup.dataplatform.source.dto.SourceUpdateRequest;
import com.worldcup.dataplatform.source.service.SourceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class SourceServiceTests {

    @Autowired
    private SourceService sourceService;

    @Autowired
    private AuditLogService auditLogService;

    private final SourceMutationContext context = new SourceMutationContext(
            "admin",
            "req-1",
            "trace-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void createsSourceAndWritesAuditLog() {
        SourceResponse created = sourceService.create(
                new SourceCreateRequest("FIFA", "OFFICIAL", "https://www.fifa.com", 5, true, "Official source"),
                context
        );

        SourceResponse found = sourceService.findById(created.id());

        assertThat(found.name()).isEqualTo("FIFA");
        assertThat(found.type()).isEqualTo("OFFICIAL");
        assertThat(found.baseUrl()).isEqualTo("https://www.fifa.com");
        assertThat(found.authorityLevel()).isEqualTo(5);
        assertThat(found.enabled()).isTrue();
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "source:create",
                "source",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void rejectsUnknownSourceType() {
        assertThatThrownBy(() -> sourceService.create(
                new SourceCreateRequest("Unknown", "SOCIAL", "https://example.com", 2, true, null),
                context
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.BAD_REQUEST);
    }

    @Test
    void updatesAndDisablesSourceWithAuditLogs() {
        SourceResponse created = sourceService.create(
                new SourceCreateRequest("FIFA", "OFFICIAL", "https://www.fifa.com", 5, true, "Official source"),
                context
        );

        SourceResponse updated = sourceService.update(
                created.id(),
                new SourceUpdateRequest("FIFA Media", "MEDIA", "https://media.fifa.com", 4, true, "Media source"),
                context
        );
        SourceResponse disabled = sourceService.setEnabled(created.id(), false, context);

        assertThat(updated.name()).isEqualTo("FIFA Media");
        assertThat(disabled.enabled()).isFalse();
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "source:update",
                "source",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "source:disable",
                "source",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void listsSourcesByTypeAndEnabledState() {
        sourceService.create(
                new SourceCreateRequest("FIFA", "OFFICIAL", "https://www.fifa.com", 5, true, null),
                context
        );
        sourceService.create(
                new SourceCreateRequest("Sports DB", "DATABASE", "https://data.example.com", 3, false, null),
                context
        );

        PageResult<SourceResponse> page = sourceService.findPage(new SourceQuery("OFFICIAL", true, null, 1, 10));

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(SourceResponse::name).containsExactly("FIFA");
    }

    @Test
    void updateMissingSourceReturnsNotFound() {
        assertThatThrownBy(() -> sourceService.update(
                404L,
                new SourceUpdateRequest("Missing", "OFFICIAL", "https://missing.example.com", 1, true, null),
                context
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }
}
