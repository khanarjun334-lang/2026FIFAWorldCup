package com.worldcup.dataplatform.sync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.sync.dto.SyncJobDeadLetterReplayRequest;
import com.worldcup.dataplatform.sync.dto.SyncJobMutationContext;
import com.worldcup.dataplatform.sync.dto.SyncJobQuery;
import com.worldcup.dataplatform.sync.dto.SyncJobReportRequest;
import com.worldcup.dataplatform.sync.dto.SyncJobResponse;
import com.worldcup.dataplatform.sync.dto.SyncJobRetryRequest;
import com.worldcup.dataplatform.sync.dto.SyncJobRunRequest;
import com.worldcup.dataplatform.sync.service.SyncJobService;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class SyncJobServiceTests {

    private static final long SOURCE_ID = 9001L;

    @Autowired
    private SyncJobService syncJobService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final SyncJobMutationContext context = new SyncJobMutationContext(
            "internal",
            "req-sync-1",
            "trace-sync-1",
            "127.0.0.1",
            "JUnit"
    );

    @BeforeEach
    void setUpSource() {
        LocalDateTime now = LocalDateTime.now();
        jdbcTemplate.update(
                """
                INSERT INTO evidence_sources (id, name, type, base_url, authority_level, enabled, notes, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                SOURCE_ID, "FIFA", "OFFICIAL", "https://www.fifa.com", 5, true, "Official source", now, now
        );
    }

    @Test
    void runIsIdempotentAndWritesAuditLog() {
        SyncJobRunRequest request = new SyncJobRunRequest(
                "SYNC-20260613-001",
                "idem-player-100",
                SOURCE_ID,
                "hash-1",
                null,
                Map.of("playerId", 100)
        );

        SyncJobResponse created = syncJobService.run("player-current-club", request, context);
        SyncJobResponse duplicate = syncJobService.run("player-current-club", request, context);

        assertThat(created.status()).isEqualTo("PENDING");
        assertThat(duplicate.id()).isEqualTo(created.id());
        assertThat(syncJobService.findById(created.id()).jobCode()).isEqualTo("player-current-club");
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "internal",
                "sync:run",
                "sync_job",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void reportSuccessAndDeadLetterTransitions() {
        SyncJobResponse successJob = createJob("idem-success", "SYNC-20260613-SUCCESS");
        SyncJobResponse failedJob = createJob("idem-failed", "SYNC-20260613-FAILED");

        SyncJobResponse success = syncJobService.report(
                successJob.id(),
                new SyncJobReportRequest("SUCCESS", null, null, 0, true),
                context
        );
        SyncJobResponse deadLetter = syncJobService.report(
                failedJob.id(),
                new SyncJobReportRequest("FAILED", "SOURCE_INVALID", "source returned invalid payload", 3, false),
                context
        );

        assertThat(success.status()).isEqualTo("SUCCESS");
        assertThat(success.failureType()).isNull();
        assertThat(deadLetter.status()).isEqualTo("DEAD_LETTER");
        assertThat(deadLetter.retryable()).isFalse();
        assertThat(deadLetter.deadLetterReason()).isEqualTo("source returned invalid payload");
    }

    @Test
    void retryAndReplayCreateNewPendingJobs() {
        SyncJobResponse retrySource = createJob("idem-retry-source", "SYNC-20260613-RETRY-SOURCE");
        SyncJobResponse failedJob = syncJobService.report(
                retrySource.id(),
                new SyncJobReportRequest("FAILED", "SOURCE_TIMEOUT", "temporary timeout", 1, true),
                context
        );
        SyncJobResponse deadLetterSource = createJob("idem-replay-source", "SYNC-20260613-REPLAY-SOURCE");
        SyncJobResponse deadLetter = syncJobService.report(
                deadLetterSource.id(),
                new SyncJobReportRequest("FAILED", "SOURCE_INVALID", "manual fix required", 3, false),
                context
        );

        SyncJobResponse retry = syncJobService.retry(
                failedJob.id(),
                new SyncJobRetryRequest("SYNC-20260613-RETRY", "temporary timeout recovered"),
                context
        );
        SyncJobResponse replay = syncJobService.replayDeadLetter(
                deadLetter.id(),
                new SyncJobDeadLetterReplayRequest("SYNC-20260613-REPLAY-SOURCE", "SYNC-20260613-REPLAY", "source fixed"),
                context
        );

        assertThat(retry.id()).isNotEqualTo(failedJob.id());
        assertThat(retry.status()).isEqualTo("PENDING");
        assertThat(retry.retryCount()).isEqualTo(2);
        assertThat(replay.id()).isNotEqualTo(deadLetter.id());
        assertThat(replay.status()).isEqualTo("PENDING");
        assertThat(replay.replayFromBatchId()).isEqualTo("SYNC-20260613-REPLAY-SOURCE");
    }

    @Test
    void listsJobsByStatusAndSource() {
        createJob("idem-list-1", "SYNC-20260613-LIST-1");
        SyncJobResponse second = createJob("idem-list-2", "SYNC-20260613-LIST-2");
        syncJobService.report(
                second.id(),
                new SyncJobReportRequest("SUCCESS", null, null, 0, true),
                context
        );

        PageResult<SyncJobResponse> page = syncJobService.findPage(new SyncJobQuery(
                null,
                null,
                SOURCE_ID,
                "PENDING",
                1,
                10
        ));

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(SyncJobResponse::id).doesNotContain(second.id());
    }

    @Test
    void runWithMissingSourceReturnsNotFound() {
        assertThatThrownBy(() -> syncJobService.run(
                "player-current-club",
                new SyncJobRunRequest("SYNC-404", "idem-missing-source", 404L, null, null, null),
                context
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    private SyncJobResponse createJob(String idempotencyKey, String batchId) {
        return syncJobService.run(
                "player-current-club",
                new SyncJobRunRequest(batchId, idempotencyKey, SOURCE_ID, "hash-" + idempotencyKey, null, null),
                context
        );
    }
}
