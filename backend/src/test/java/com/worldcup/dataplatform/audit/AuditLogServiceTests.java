package com.worldcup.dataplatform.audit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.dto.AuditLogResponse;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class AuditLogServiceTests {

    @Autowired
    private AuditLogService auditLogService;

    @Test
    void recordsAuditLogAndFindsItByActor() {
        auditLogService.record(new AuditLogRecordCommand(
                "admin",
                "competition:create",
                "competition",
                "1",
                "req-1",
                "trace-1",
                "127.0.0.1",
                "JUnit",
                "{\"before\":null}",
                "{\"after\":{\"name\":\"World Cup\"}}",
                "SUCCESS"
        ));

        PageResult<AuditLogResponse> page = auditLogService.findPage(
                new AuditLogQuery("admin", null, null, null, 1, 10)
        );

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).hasSize(1);
        assertThat(page.list().getFirst().actor()).isEqualTo("admin");
        assertThat(page.list().getFirst().action()).isEqualTo("competition:create");
        assertThat(page.list().getFirst().targetType()).isEqualTo("competition");
        assertThat(page.list().getFirst().targetId()).isEqualTo("1");
        assertThat(page.list().getFirst().result()).isEqualTo("SUCCESS");
    }

    @Test
    void rejectsRecordWithoutActor() {
        AuditLogRecordCommand command = new AuditLogRecordCommand(
                " ",
                "competition:create",
                "competition",
                "1",
                "req-1",
                "trace-1",
                "127.0.0.1",
                "JUnit",
                null,
                "{}",
                "SUCCESS"
        );

        assertThatThrownBy(() -> auditLogService.record(command))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.BAD_REQUEST);
    }
}
