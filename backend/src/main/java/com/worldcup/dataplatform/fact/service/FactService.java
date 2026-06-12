package com.worldcup.dataplatform.fact.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.dictionary.service.DictionaryService;
import com.worldcup.dataplatform.fact.dto.FactCreateRequest;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactQuery;
import com.worldcup.dataplatform.fact.dto.FactResponse;
import com.worldcup.dataplatform.fact.dto.FactStateUpdateRequest;
import com.worldcup.dataplatform.fact.mapper.FactMapper;
import com.worldcup.dataplatform.fact.model.Fact;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class FactService {

    private static final String REVIEW_STATE_DICT = "review_state";
    private static final String PUBLISH_STATE_DICT = "publish_state";
    private static final String REVIEW_PENDING = "PENDING";
    private static final String PUBLISH_DRAFT = "DRAFT";
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final FactMapper factMapper;
    private final DictionaryService dictionaryService;
    private final AuditLogService auditLogService;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    public FactService(
            FactMapper factMapper,
            DictionaryService dictionaryService,
            AuditLogService auditLogService,
            IdGenerator idGenerator,
            ObjectMapper objectMapper
    ) {
        this.factMapper = factMapper;
        this.dictionaryService = dictionaryService;
        this.auditLogService = auditLogService;
        this.idGenerator = idGenerator;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public FactResponse create(FactCreateRequest request, FactMutationContext context) {
        validateCreateRequest(request);
        LocalDateTime now = LocalDateTime.now();

        Fact fact = new Fact();
        fact.setId(idGenerator.nextId());
        fact.setEntityType(request.entityType().trim());
        fact.setEntityId(request.entityId().trim());
        fact.setFactKey(request.factKey().trim());
        fact.setValueType(request.valueType().trim());
        fact.setValueJson(toJson(request.valueJson()));
        fact.setEffectiveAt(request.effectiveAt());
        fact.setSourceHash(trimToNull(request.sourceHash()));
        fact.setVersionParentId(null);
        fact.setConfidence(request.confidence());
        fact.setReviewState(REVIEW_PENDING);
        fact.setPublishState(PUBLISH_DRAFT);
        fact.setCurrentVersion(1);
        fact.setSummary(trimToNull(request.summary()));
        fact.setCreatedAt(now);
        fact.setUpdatedAt(now);
        fact.setDeletedAt(null);

        factMapper.insert(fact);
        FactResponse response = toResponse(fact);
        recordAudit("fact:create", fact.getId(), null, response, context);
        return response;
    }

    @Transactional
    public FactResponse updateState(Long factId, FactStateUpdateRequest request, FactMutationContext context) {
        validateFactId(factId);
        if (request == null || (!StringUtils.hasText(request.reviewState()) && !StringUtils.hasText(request.publishState()))) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "reviewState or publishState is required");
        }

        Fact existing = requireFact(factId);
        FactResponse before = toResponse(existing);
        String reviewState = StringUtils.hasText(request.reviewState())
                ? normalizeReviewState(request.reviewState())
                : existing.getReviewState();
        String publishState = StringUtils.hasText(request.publishState())
                ? normalizePublishState(request.publishState())
                : existing.getPublishState();

        existing.setReviewState(reviewState);
        existing.setPublishState(publishState);
        if (request.summary() != null) {
            existing.setSummary(trimToNull(request.summary()));
        }
        existing.setUpdatedAt(LocalDateTime.now());

        factMapper.updateState(existing);
        FactResponse after = toResponse(existing);
        recordAudit("fact:state:update", factId, before, after, context);
        return after;
    }

    public FactResponse findById(Long factId) {
        validateFactId(factId);
        return toResponse(requireFact(factId));
    }

    public PageResult<FactResponse> findPage(FactQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        FactQuery normalizedQuery = new FactQuery(
                trimToNull(query.entityType()),
                trimToNull(query.entityId()),
                trimToNull(query.factKey()),
                normalizeOptionalReviewState(query.reviewState()),
                normalizeOptionalPublishState(query.publishState()),
                trimToNull(query.keyword()),
                page,
                pageSize
        );
        int offset = (page - 1) * pageSize;
        long total = factMapper.countByQuery(normalizedQuery);
        return PageResult.of(
                page,
                pageSize,
                total,
                factMapper.selectPage(normalizedQuery, pageSize, offset)
                        .stream()
                        .map(this::toResponse)
                        .toList()
        );
    }

    private Fact requireFact(Long factId) {
        Fact fact = factMapper.selectById(factId);
        if (fact == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "fact not found");
        }
        return fact;
    }

    private void validateCreateRequest(FactCreateRequest request) {
        validateText(request.entityType(), "entityType is required");
        validateText(request.entityId(), "entityId is required");
        validateText(request.factKey(), "factKey is required");
        validateText(request.valueType(), "valueType is required");
        if (request.valueJson() == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "valueJson is required");
        }
    }

    private void validateFactId(Long factId) {
        if (factId == null || factId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "factId is invalid");
        }
    }

    private void validateText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, message);
        }
    }

    private String normalizeOptionalReviewState(String reviewState) {
        if (!StringUtils.hasText(reviewState)) {
            return null;
        }
        return normalizeReviewState(reviewState);
    }

    private String normalizeReviewState(String reviewState) {
        String normalized = reviewState.trim();
        if (!dictionaryService.existsEnabled(REVIEW_STATE_DICT, normalized)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "reviewState is invalid");
        }
        return normalized;
    }

    private String normalizeOptionalPublishState(String publishState) {
        if (!StringUtils.hasText(publishState)) {
            return null;
        }
        return normalizePublishState(publishState);
    }

    private String normalizePublishState(String publishState) {
        String normalized = publishState.trim();
        if (!dictionaryService.existsEnabled(PUBLISH_STATE_DICT, normalized)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "publishState is invalid");
        }
        return normalized;
    }

    private FactResponse toResponse(Fact fact) {
        return FactResponse.from(fact, fromJson(fact.getValueJson()));
    }

    private Object fromJson(String json) {
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize fact value");
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to serialize fact value");
        }
    }

    private void recordAudit(
            String action,
            Long factId,
            FactResponse before,
            FactResponse after,
            FactMutationContext context
    ) {
        auditLogService.record(new AuditLogRecordCommand(
                StringUtils.hasText(context.actor()) ? context.actor() : "unknown",
                action,
                "fact",
                String.valueOf(factId),
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent(),
                before == null ? null : toJson(before),
                after == null ? null : toJson(after),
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
