package com.worldcup.dataplatform.evidence.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.evidence.dto.EvidenceCreateRequest;
import com.worldcup.dataplatform.evidence.dto.EvidenceMutationContext;
import com.worldcup.dataplatform.evidence.dto.EvidenceQuery;
import com.worldcup.dataplatform.evidence.dto.EvidenceResponse;
import com.worldcup.dataplatform.evidence.mapper.EvidenceMapper;
import com.worldcup.dataplatform.evidence.model.Evidence;
import com.worldcup.dataplatform.fact.service.FactService;
import com.worldcup.dataplatform.source.service.SourceService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class EvidenceService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final EvidenceMapper evidenceMapper;
    private final FactService factService;
    private final SourceService sourceService;
    private final AuditLogService auditLogService;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    public EvidenceService(
            EvidenceMapper evidenceMapper,
            FactService factService,
            SourceService sourceService,
            AuditLogService auditLogService,
            IdGenerator idGenerator,
            ObjectMapper objectMapper
    ) {
        this.evidenceMapper = evidenceMapper;
        this.factService = factService;
        this.sourceService = sourceService;
        this.auditLogService = auditLogService;
        this.idGenerator = idGenerator;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public EvidenceResponse addToFact(Long factId, EvidenceCreateRequest request, EvidenceMutationContext context) {
        validateFactId(factId);
        validateCreateRequest(request);
        factService.findById(factId);
        sourceService.findById(request.sourceId());

        LocalDateTime now = LocalDateTime.now();
        Evidence evidence = new Evidence();
        evidence.setId(idGenerator.nextId());
        evidence.setFactId(factId);
        evidence.setSourceId(request.sourceId());
        evidence.setUrl(request.url().trim());
        evidence.setSourceTitle(trimToNull(request.sourceTitle()));
        evidence.setExcerpt(trimToNull(request.excerpt()));
        evidence.setSnapshotUrl(trimToNull(request.snapshotUrl()));
        evidence.setCapturedAt(request.capturedAt());
        evidence.setReliabilityScore(request.reliabilityScore());
        evidence.setConflict(request.conflict() != null && request.conflict());
        evidence.setRawPayload(toJsonOrNull(request.rawPayload()));
        evidence.setCreatedAt(now);
        evidence.setUpdatedAt(now);

        evidenceMapper.insert(evidence);
        EvidenceResponse response = toResponse(evidence);
        recordAudit("evidence:create", evidence.getId(), null, response, context);
        return response;
    }

    @Transactional
    public EvidenceResponse setConflict(Long evidenceId, boolean conflict, EvidenceMutationContext context) {
        validateEvidenceId(evidenceId);
        Evidence existing = requireEvidence(evidenceId);
        EvidenceResponse before = toResponse(existing);

        existing.setConflict(conflict);
        existing.setUpdatedAt(LocalDateTime.now());

        evidenceMapper.updateConflict(existing);
        EvidenceResponse after = toResponse(existing);
        recordAudit("evidence:conflict:update", evidenceId, before, after, context);
        return after;
    }

    public EvidenceResponse findById(Long evidenceId) {
        validateEvidenceId(evidenceId);
        return toResponse(requireEvidence(evidenceId));
    }

    public PageResult<EvidenceResponse> findPage(EvidenceQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        EvidenceQuery normalizedQuery = new EvidenceQuery(
                query.factId(),
                query.sourceId(),
                query.conflict(),
                trimToNull(query.keyword()),
                page,
                pageSize
        );
        int offset = (page - 1) * pageSize;
        long total = evidenceMapper.countByQuery(normalizedQuery);
        return PageResult.of(
                page,
                pageSize,
                total,
                evidenceMapper.selectPage(normalizedQuery, pageSize, offset)
                        .stream()
                        .map(this::toResponse)
                        .toList()
        );
    }

    private Evidence requireEvidence(Long evidenceId) {
        Evidence evidence = evidenceMapper.selectById(evidenceId);
        if (evidence == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "evidence not found");
        }
        return evidence;
    }

    private void validateCreateRequest(EvidenceCreateRequest request) {
        if (request.sourceId() == null || request.sourceId() < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "sourceId is invalid");
        }
        if (!StringUtils.hasText(request.url())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "url is required");
        }
    }

    private void validateFactId(Long factId) {
        if (factId == null || factId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "factId is invalid");
        }
    }

    private void validateEvidenceId(Long evidenceId) {
        if (evidenceId == null || evidenceId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "evidenceId is invalid");
        }
    }

    private EvidenceResponse toResponse(Evidence evidence) {
        return EvidenceResponse.from(evidence, fromJsonOrNull(evidence.getRawPayload()));
    }

    private Object fromJsonOrNull(String json) {
        if (!StringUtils.hasText(json)) {
            return null;
        }
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize evidence payload");
        }
    }

    private String toJsonOrNull(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to serialize evidence payload");
        }
    }

    private void recordAudit(
            String action,
            Long evidenceId,
            EvidenceResponse before,
            EvidenceResponse after,
            EvidenceMutationContext context
    ) {
        auditLogService.record(new AuditLogRecordCommand(
                StringUtils.hasText(context.actor()) ? context.actor() : "unknown",
                action,
                "evidence",
                String.valueOf(evidenceId),
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent(),
                before == null ? null : toJsonOrNull(before),
                after == null ? null : toJsonOrNull(after),
                "SUCCESS"
        ));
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
