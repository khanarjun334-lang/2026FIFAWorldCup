package com.worldcup.dataplatform.sync.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.source.mapper.EvidenceSourceMapper;
import com.worldcup.dataplatform.source.model.EvidenceSource;
import com.worldcup.dataplatform.sync.dto.SyncJobDeadLetterReplayRequest;
import com.worldcup.dataplatform.sync.dto.SyncJobMutationContext;
import com.worldcup.dataplatform.sync.dto.SyncJobQuery;
import com.worldcup.dataplatform.sync.dto.SyncJobReportRequest;
import com.worldcup.dataplatform.sync.dto.SyncJobResponse;
import com.worldcup.dataplatform.sync.dto.SyncJobRetryRequest;
import com.worldcup.dataplatform.sync.dto.SyncJobRunRequest;
import com.worldcup.dataplatform.sync.mapper.SyncJobMapper;
import com.worldcup.dataplatform.sync.model.SyncJob;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class SyncJobService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_RUNNING = "RUNNING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";
    private static final String STATUS_DEAD_LETTER = "DEAD_LETTER";
    private static final int DEFAULT_MAX_RETRY_COUNT = 3;
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> REPORT_STATUSES = Set.of(
            STATUS_PENDING,
            STATUS_RUNNING,
            STATUS_SUCCESS,
            STATUS_FAILED,
            STATUS_DEAD_LETTER
    );

    private final SyncJobMapper syncJobMapper;
    private final EvidenceSourceMapper evidenceSourceMapper;
    private final AuditLogService auditLogService;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    public SyncJobService(
            SyncJobMapper syncJobMapper,
            EvidenceSourceMapper evidenceSourceMapper,
            AuditLogService auditLogService,
            IdGenerator idGenerator,
            ObjectMapper objectMapper
    ) {
        this.syncJobMapper = syncJobMapper;
        this.evidenceSourceMapper = evidenceSourceMapper;
        this.auditLogService = auditLogService;
        this.idGenerator = idGenerator;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public SyncJobResponse run(String jobCode, SyncJobRunRequest request, SyncJobMutationContext context) {
        validateText(jobCode, "jobCode is required");
        validateText(request.jobBatchId(), "jobBatchId is required");
        validateText(request.idempotencyKey(), "idempotencyKey is required");
        validateSource(request.sourceId());

        SyncJob existing = syncJobMapper.selectByIdempotencyKey(request.idempotencyKey().trim());
        if (existing != null) {
            return SyncJobResponse.from(existing);
        }

        LocalDateTime now = LocalDateTime.now();
        SyncJob syncJob = new SyncJob();
        syncJob.setId(idGenerator.nextId());
        syncJob.setJobCode(jobCode.trim());
        syncJob.setJobBatchId(request.jobBatchId().trim());
        syncJob.setIdempotencyKey(request.idempotencyKey().trim());
        syncJob.setSourceId(request.sourceId());
        syncJob.setSourceHash(trimToNull(request.sourceHash()));
        syncJob.setStatus(STATUS_PENDING);
        syncJob.setRetryCount(0);
        syncJob.setMaxRetryCount(DEFAULT_MAX_RETRY_COUNT);
        syncJob.setRetryable(true);
        syncJob.setReplayFromBatchId(trimToNull(request.replayFromBatchId()));
        syncJob.setRawPayload(toJson(request.rawPayload()));
        syncJob.setCreatedAt(now);
        syncJob.setUpdatedAt(now);

        syncJobMapper.insert(syncJob);
        SyncJobResponse response = SyncJobResponse.from(syncJob);
        recordAudit("sync:run", syncJob.getId(), null, response, context);
        return response;
    }

    @Transactional
    public SyncJobResponse report(Long jobId, SyncJobReportRequest request, SyncJobMutationContext context) {
        validateJobId(jobId);
        validateText(request.status(), "status is required");
        String reportedStatus = request.status().trim().toUpperCase();
        if (!REPORT_STATUSES.contains(reportedStatus)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "status is invalid");
        }

        SyncJob existing = requireJob(jobId);
        SyncJobResponse before = SyncJobResponse.from(existing);
        int retryCount = request.retryCount() == null ? existing.getRetryCount() : Math.max(request.retryCount(), 0);
        boolean retryable = request.retryable() == null || request.retryable();
        String nextStatus = resolveReportedStatus(reportedStatus, retryable, retryCount, existing.getMaxRetryCount());

        existing.setStatus(nextStatus);
        existing.setRetryCount(retryCount);
        existing.setFailureType(STATUS_SUCCESS.equals(nextStatus) ? null : trimToNull(request.failureType()));
        existing.setRetryable(!STATUS_DEAD_LETTER.equals(nextStatus) && retryable);
        existing.setDeadLetterReason(STATUS_DEAD_LETTER.equals(nextStatus) ? trimToNull(request.errorMessage()) : null);
        existing.setUpdatedAt(LocalDateTime.now());

        syncJobMapper.update(existing);
        SyncJobResponse after = SyncJobResponse.from(existing);
        recordAudit("sync:report", jobId, before, after, context);
        return after;
    }

    @Transactional
    public SyncJobResponse retry(Long jobId, SyncJobRetryRequest request, SyncJobMutationContext context) {
        validateJobId(jobId);
        validateText(request.jobBatchId(), "jobBatchId is required");

        SyncJob existing = requireJob(jobId);
        if (!STATUS_FAILED.equals(existing.getStatus()) && !STATUS_DEAD_LETTER.equals(existing.getStatus())) {
            throw new BusinessException(ErrorCode.CONFLICT, "only failed jobs can be retried");
        }
        validateSource(existing.getSourceId());

        SyncJob retryJob = createFollowUpJob(
                existing,
                request.jobBatchId(),
                "retry:" + existing.getId() + ":" + request.jobBatchId().trim(),
                existing.getReplayFromBatchId(),
                Math.max(existing.getRetryCount() == null ? 0 : existing.getRetryCount(), 0)
        );
        SyncJobResponse response = SyncJobResponse.from(retryJob);
        recordAudit("sync:retry", retryJob.getId(), SyncJobResponse.from(existing), response, context);
        return response;
    }

    @Transactional
    public SyncJobResponse replayDeadLetter(
            Long jobId,
            SyncJobDeadLetterReplayRequest request,
            SyncJobMutationContext context
    ) {
        validateJobId(jobId);
        validateText(request.replayFromBatchId(), "replayFromBatchId is required");
        validateText(request.jobBatchId(), "jobBatchId is required");

        SyncJob existing = requireJob(jobId);
        if (!STATUS_DEAD_LETTER.equals(existing.getStatus())) {
            throw new BusinessException(ErrorCode.CONFLICT, "only dead-letter jobs can be replayed");
        }
        validateSource(existing.getSourceId());

        SyncJob replayJob = createFollowUpJob(
                existing,
                request.jobBatchId(),
                "replay:" + existing.getId() + ":" + request.jobBatchId().trim(),
                request.replayFromBatchId(),
                0
        );
        SyncJobResponse response = SyncJobResponse.from(replayJob);
        recordAudit("sync:dead-letter-replay", replayJob.getId(), SyncJobResponse.from(existing), response, context);
        return response;
    }

    public SyncJobResponse findById(Long jobId) {
        validateJobId(jobId);
        return SyncJobResponse.from(requireJob(jobId));
    }

    public PageResult<SyncJobResponse> findPage(SyncJobQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        SyncJobQuery normalizedQuery = new SyncJobQuery(
                trimToNull(query.jobCode()),
                trimToNull(query.jobBatchId()),
                query.sourceId(),
                trimToNull(query.status()),
                page,
                pageSize
        );
        int offset = (page - 1) * pageSize;
        long total = syncJobMapper.countByQuery(normalizedQuery);
        return PageResult.of(
                page,
                pageSize,
                total,
                syncJobMapper.selectPage(normalizedQuery, pageSize, offset)
                        .stream()
                        .map(SyncJobResponse::from)
                        .toList()
        );
    }

    private SyncJob createFollowUpJob(
            SyncJob existing,
            String jobBatchId,
            String idempotencyKey,
            String replayFromBatchId,
            int retryCount
    ) {
        SyncJob duplicate = syncJobMapper.selectByIdempotencyKey(idempotencyKey);
        if (duplicate != null) {
            return duplicate;
        }

        LocalDateTime now = LocalDateTime.now();
        SyncJob next = new SyncJob();
        next.setId(idGenerator.nextId());
        next.setJobCode(existing.getJobCode());
        next.setJobBatchId(jobBatchId.trim());
        next.setIdempotencyKey(idempotencyKey);
        next.setSourceId(existing.getSourceId());
        next.setSourceHash(existing.getSourceHash());
        next.setStatus(STATUS_PENDING);
        next.setRetryCount(retryCount + 1);
        next.setMaxRetryCount(existing.getMaxRetryCount());
        next.setRetryable(true);
        next.setReplayFromBatchId(trimToNull(replayFromBatchId));
        next.setRawPayload(existing.getRawPayload());
        next.setCreatedAt(now);
        next.setUpdatedAt(now);
        syncJobMapper.insert(next);
        return next;
    }

    private String resolveReportedStatus(String status, boolean retryable, int retryCount, int maxRetryCount) {
        if (STATUS_FAILED.equals(status) && (!retryable || retryCount >= maxRetryCount)) {
            return STATUS_DEAD_LETTER;
        }
        return status;
    }

    private SyncJob requireJob(Long jobId) {
        SyncJob syncJob = syncJobMapper.selectById(jobId);
        if (syncJob == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "sync job not found");
        }
        return syncJob;
    }

    private void validateSource(Long sourceId) {
        if (sourceId == null) {
            return;
        }
        EvidenceSource source = evidenceSourceMapper.selectById(sourceId);
        if (source == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "source not found");
        }
        if (!Boolean.TRUE.equals(source.getEnabled())) {
            throw new BusinessException(ErrorCode.CONFLICT, "source is disabled");
        }
    }

    private void validateJobId(Long jobId) {
        if (jobId == null || jobId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "jobId is invalid");
        }
    }

    private void validateText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, message);
        }
    }

    private void recordAudit(
            String action,
            Long jobId,
            SyncJobResponse before,
            SyncJobResponse after,
            SyncJobMutationContext context
    ) {
        auditLogService.record(new AuditLogRecordCommand(
                StringUtils.hasText(context.actor()) ? context.actor() : "internal",
                action,
                "sync_job",
                String.valueOf(jobId),
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent(),
                toJson(before),
                toJson(after),
                "SUCCESS"
        ));
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to serialize sync payload");
        }
    }

    private int normalizePage(Integer page) {
        if (page == null || page < 1) {
            return DEFAULT_PAGE;
        }
        return page;
    }

    private int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
