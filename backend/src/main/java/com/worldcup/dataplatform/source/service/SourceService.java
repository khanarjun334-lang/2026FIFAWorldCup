package com.worldcup.dataplatform.source.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.dictionary.service.DictionaryService;
import com.worldcup.dataplatform.source.dto.SourceCreateRequest;
import com.worldcup.dataplatform.source.dto.SourceMutationContext;
import com.worldcup.dataplatform.source.dto.SourceQuery;
import com.worldcup.dataplatform.source.dto.SourceResponse;
import com.worldcup.dataplatform.source.dto.SourceUpdateRequest;
import com.worldcup.dataplatform.source.mapper.EvidenceSourceMapper;
import com.worldcup.dataplatform.source.model.EvidenceSource;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class SourceService {

    private static final String SOURCE_TYPE_DICT = "source_type";
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final EvidenceSourceMapper evidenceSourceMapper;
    private final DictionaryService dictionaryService;
    private final AuditLogService auditLogService;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    public SourceService(
            EvidenceSourceMapper evidenceSourceMapper,
            DictionaryService dictionaryService,
            AuditLogService auditLogService,
            IdGenerator idGenerator,
            ObjectMapper objectMapper
    ) {
        this.evidenceSourceMapper = evidenceSourceMapper;
        this.dictionaryService = dictionaryService;
        this.auditLogService = auditLogService;
        this.idGenerator = idGenerator;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public SourceResponse create(SourceCreateRequest request, SourceMutationContext context) {
        validateRequest(request.name(), request.type(), request.baseUrl(), request.authorityLevel());
        LocalDateTime now = LocalDateTime.now();

        EvidenceSource source = new EvidenceSource();
        source.setId(idGenerator.nextId());
        source.setName(request.name().trim());
        source.setType(request.type().trim());
        source.setBaseUrl(request.baseUrl().trim());
        source.setAuthorityLevel(request.authorityLevel());
        source.setEnabled(request.enabled() == null || request.enabled());
        source.setNotes(trimToNull(request.notes()));
        source.setCreatedAt(now);
        source.setUpdatedAt(now);

        evidenceSourceMapper.insert(source);
        SourceResponse response = SourceResponse.from(source);
        recordAudit("source:create", source.getId(), null, response, context);
        return response;
    }

    @Transactional
    public SourceResponse update(Long sourceId, SourceUpdateRequest request, SourceMutationContext context) {
        validateSourceId(sourceId);
        validateRequest(request.name(), request.type(), request.baseUrl(), request.authorityLevel());

        EvidenceSource existing = requireSource(sourceId);
        SourceResponse before = SourceResponse.from(existing);
        existing.setName(request.name().trim());
        existing.setType(request.type().trim());
        existing.setBaseUrl(request.baseUrl().trim());
        existing.setAuthorityLevel(request.authorityLevel());
        existing.setEnabled(request.enabled() == null || request.enabled());
        existing.setNotes(trimToNull(request.notes()));
        existing.setUpdatedAt(LocalDateTime.now());

        evidenceSourceMapper.update(existing);
        SourceResponse after = SourceResponse.from(existing);
        recordAudit("source:update", sourceId, before, after, context);
        return after;
    }

    @Transactional
    public SourceResponse setEnabled(Long sourceId, boolean enabled, SourceMutationContext context) {
        validateSourceId(sourceId);
        EvidenceSource existing = requireSource(sourceId);
        SourceResponse before = SourceResponse.from(existing);
        existing.setEnabled(enabled);
        existing.setUpdatedAt(LocalDateTime.now());

        evidenceSourceMapper.update(existing);
        SourceResponse after = SourceResponse.from(existing);
        recordAudit(enabled ? "source:enable" : "source:disable", sourceId, before, after, context);
        return after;
    }

    public SourceResponse findById(Long sourceId) {
        validateSourceId(sourceId);
        return SourceResponse.from(requireSource(sourceId));
    }

    public PageResult<SourceResponse> findPage(SourceQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        SourceQuery normalizedQuery = new SourceQuery(
                trimToNull(query.type()),
                query.enabled(),
                trimToNull(query.keyword()),
                page,
                pageSize
        );
        int offset = (page - 1) * pageSize;
        long total = evidenceSourceMapper.countByQuery(normalizedQuery);
        return PageResult.of(
                page,
                pageSize,
                total,
                evidenceSourceMapper.selectPage(normalizedQuery, pageSize, offset)
                        .stream()
                        .map(SourceResponse::from)
                        .toList()
        );
    }

    private EvidenceSource requireSource(Long sourceId) {
        EvidenceSource source = evidenceSourceMapper.selectById(sourceId);
        if (source == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "source not found");
        }
        return source;
    }

    private void validateRequest(String name, String type, String baseUrl, Integer authorityLevel) {
        if (!StringUtils.hasText(name)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "name is required");
        }
        if (!StringUtils.hasText(type)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "type is required");
        }
        if (!dictionaryService.existsEnabled(SOURCE_TYPE_DICT, type.trim())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "source type is invalid");
        }
        if (!StringUtils.hasText(baseUrl)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "baseUrl is required");
        }
        if (authorityLevel == null || authorityLevel < 1 || authorityLevel > 5) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "authorityLevel must be between 1 and 5");
        }
    }

    private void validateSourceId(Long sourceId) {
        if (sourceId == null || sourceId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "sourceId is invalid");
        }
    }

    private void recordAudit(
            String action,
            Long sourceId,
            SourceResponse before,
            SourceResponse after,
            SourceMutationContext context
    ) {
        auditLogService.record(new AuditLogRecordCommand(
                StringUtils.hasText(context.actor()) ? context.actor() : "unknown",
                action,
                "source",
                String.valueOf(sourceId),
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to serialize audit payload");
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
