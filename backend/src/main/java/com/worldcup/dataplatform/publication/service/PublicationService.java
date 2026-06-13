package com.worldcup.dataplatform.publication.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.approval.dto.ApprovalResponse;
import com.worldcup.dataplatform.approval.service.ApprovalService;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactResponse;
import com.worldcup.dataplatform.fact.dto.FactStateUpdateRequest;
import com.worldcup.dataplatform.fact.service.FactService;
import com.worldcup.dataplatform.publication.dto.PublicationMutationContext;
import com.worldcup.dataplatform.publication.dto.PublicationPublishRequest;
import com.worldcup.dataplatform.publication.dto.PublicationPublishResponse;
import com.worldcup.dataplatform.publication.dto.PublicationQuery;
import com.worldcup.dataplatform.publication.dto.PublicationRecordResponse;
import com.worldcup.dataplatform.publication.dto.PublicationRollbackRequest;
import com.worldcup.dataplatform.publication.dto.PublicationRollbackResponse;
import com.worldcup.dataplatform.publication.dto.PublicationSnapshotResponse;
import com.worldcup.dataplatform.publication.mapper.PublicationRecordMapper;
import com.worldcup.dataplatform.publication.mapper.PublicationSnapshotMapper;
import com.worldcup.dataplatform.publication.model.PublicationRecord;
import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class PublicationService {

    private static final String APPROVAL_STATUS_APPROVED = "APPROVED";
    private static final String APPROVAL_TYPE_PUBLICATION = "PUBLICATION";
    private static final String APPROVAL_TYPE_ROLLBACK = "ROLLBACK";
    private static final String TARGET_TYPE_FACT = "fact";
    private static final String TARGET_TYPE_PUBLICATION = "publication";
    private static final String REVIEW_STATE_APPROVED = "APPROVED";
    private static final String PUBLISH_STATUS_PUBLISHED = "PUBLISHED";
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final PublicationSnapshotMapper publicationSnapshotMapper;
    private final PublicationRecordMapper publicationRecordMapper;
    private final FactService factService;
    private final ApprovalService approvalService;
    private final AuditLogService auditLogService;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    public PublicationService(
            PublicationSnapshotMapper publicationSnapshotMapper,
            PublicationRecordMapper publicationRecordMapper,
            FactService factService,
            ApprovalService approvalService,
            AuditLogService auditLogService,
            IdGenerator idGenerator,
            ObjectMapper objectMapper
    ) {
        this.publicationSnapshotMapper = publicationSnapshotMapper;
        this.publicationRecordMapper = publicationRecordMapper;
        this.factService = factService;
        this.approvalService = approvalService;
        this.auditLogService = auditLogService;
        this.idGenerator = idGenerator;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public PublicationPublishResponse publish(
            Long factId,
            PublicationPublishRequest request,
            PublicationMutationContext context
    ) {
        validateFactId(factId);
        validatePublishRequest(request);
        String actor = requireActor(context);
        String publicationBatchId = requireText(request.publicationBatchId(), "publicationBatchId is required");

        FactResponse fact = factService.findById(factId);
        if (!REVIEW_STATE_APPROVED.equals(fact.reviewState())) {
            throw new BusinessException(ErrorCode.CONFLICT, "fact is not approved for publication");
        }

        ApprovalResponse approval = approvalService.findById(request.approvalRecordId());
        validateApproval(
                approval,
                APPROVAL_TYPE_PUBLICATION,
                TARGET_TYPE_FACT,
                String.valueOf(factId)
        );
        if (publicationSnapshotMapper.selectByBatchAndEntity(
                publicationBatchId,
                fact.entityType(),
                fact.entityId()
        ) != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "publication snapshot already exists for batch and entity");
        }

        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> snapshotPayload = snapshotPayload(publicationBatchId, fact);
        String snapshotJson = toJson(snapshotPayload);

        PublicationSnapshot snapshot = new PublicationSnapshot();
        snapshot.setId(idGenerator.nextId());
        snapshot.setPublicationBatchId(publicationBatchId);
        snapshot.setEntityType(fact.entityType());
        snapshot.setEntityId(fact.entityId());
        snapshot.setSnapshotJson(snapshotJson);
        snapshot.setSnapshotHash(sha256Hex(snapshotJson));
        snapshot.setSourceFactId(fact.id());
        snapshot.setSourceVersion(fact.currentVersion());
        snapshot.setCurrent(true);
        snapshot.setCreatedAt(now);
        snapshot.setUpdatedAt(now);

        clearCurrentByEntityAndFactKey(fact.entityType(), fact.entityId(), fact.factKey(), now);
        publicationSnapshotMapper.insert(snapshot);

        PublicationRecord record = new PublicationRecord();
        record.setId(idGenerator.nextId());
        record.setFactId(fact.id());
        record.setPublishedVersion(fact.currentVersion());
        record.setPublishStatus(PUBLISH_STATUS_PUBLISHED);
        record.setPublicationBatchId(publicationBatchId);
        record.setSnapshotId(snapshot.getId());
        record.setPublishedAt(now);
        record.setPublishedBy(actor);
        record.setPublishNote(trimToNull(request.publishNote()));
        record.setApprovalRecordId(approval.id());
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        publicationRecordMapper.insert(record);

        factService.updateState(
                fact.id(),
                new FactStateUpdateRequest(null, PUBLISH_STATUS_PUBLISHED, null),
                factContext(context)
        );

        PublicationPublishResponse response = new PublicationPublishResponse(
                PublicationRecordResponse.from(record),
                PublicationSnapshotResponse.from(snapshot, snapshotPayload)
        );
        recordAudit(
                "publication:publish",
                "publication_record",
                String.valueOf(record.getId()),
                null,
                response,
                context
        );
        return response;
    }

    @Transactional
    public PublicationRollbackResponse rollback(
            String publicationBatchId,
            PublicationRollbackRequest request,
            PublicationMutationContext context
    ) {
        String batchId = requireText(publicationBatchId, "publicationBatchId is required");
        validateRollbackRequest(request);
        requireActor(context);
        ApprovalResponse approval = approvalService.findById(request.approvalRecordId());
        validateApproval(
                approval,
                APPROVAL_TYPE_ROLLBACK,
                TARGET_TYPE_PUBLICATION,
                batchId
        );

        List<PublicationSnapshot> snapshots = publicationSnapshotMapper.selectByBatch(batchId);
        if (snapshots.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "publication batch not found");
        }

        LocalDateTime now = LocalDateTime.now();
        for (PublicationSnapshot snapshot : snapshots) {
            clearCurrentByEntityAndFactKey(
                    snapshot.getEntityType(),
                    snapshot.getEntityId(),
                    snapshotFactKey(snapshot),
                    now
            );
            publicationSnapshotMapper.setCurrent(snapshot.getId(), now);
        }

        PublicationRollbackResponse response = new PublicationRollbackResponse(
                batchId,
                snapshots.size(),
                trimToNull(request.reason())
        );
        recordAudit(
                "publication:rollback",
                "publication_batch",
                batchId,
                null,
                response,
                context
        );
        return response;
    }

    public PublicationSnapshotResponse findCurrentSnapshot(String entityType, String entityId) {
        String normalizedEntityType = requireText(entityType, "entityType is required");
        String normalizedEntityId = requireText(entityId, "entityId is required");
        PublicationSnapshot snapshot = publicationSnapshotMapper.selectCurrentByEntity(
                normalizedEntityType,
                normalizedEntityId
        );
        if (snapshot == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "current publication snapshot not found");
        }
        return PublicationSnapshotResponse.from(snapshot, fromJson(snapshot.getSnapshotJson()));
    }

    public PageResult<PublicationRecordResponse> findPage(PublicationQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        PublicationQuery normalizedQuery = new PublicationQuery(
                query.factId(),
                trimToNull(query.publishStatus()),
                trimToNull(query.publicationBatchId()),
                trimToNull(query.publishedBy()),
                page,
                pageSize
        );
        int offset = (page - 1) * pageSize;
        long total = publicationRecordMapper.countByQuery(normalizedQuery);
        return PageResult.of(
                page,
                pageSize,
                total,
                publicationRecordMapper.selectPage(normalizedQuery, pageSize, offset)
                        .stream()
                        .map(PublicationRecordResponse::from)
                        .toList()
        );
    }

    private void validatePublishRequest(PublicationPublishRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "publish request is required");
        }
        if (request.approvalRecordId() == null || request.approvalRecordId() < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "approvalRecordId is invalid");
        }
    }

    private void validateRollbackRequest(PublicationRollbackRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "rollback request is required");
        }
        if (request.approvalRecordId() == null || request.approvalRecordId() < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "approvalRecordId is invalid");
        }
    }

    private void validateApproval(
            ApprovalResponse approval,
            String expectedApprovalType,
            String expectedTargetType,
            String expectedTargetId
    ) {
        if (!APPROVAL_STATUS_APPROVED.equals(approval.status())) {
            throw new BusinessException(ErrorCode.CONFLICT, "approval is not approved");
        }
        if (!expectedApprovalType.equalsIgnoreCase(approval.approvalType())
                || !expectedTargetType.equalsIgnoreCase(approval.targetType())
                || !expectedTargetId.equals(approval.targetId())) {
            throw new BusinessException(ErrorCode.CONFLICT, "approval does not match publication operation");
        }
    }

    private Map<String, Object> snapshotPayload(String publicationBatchId, FactResponse fact) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("publicationBatchId", publicationBatchId);
        payload.put("entityType", fact.entityType());
        payload.put("entityId", fact.entityId());
        payload.put("factKey", fact.factKey());
        payload.put("valueType", fact.valueType());
        payload.put("valueJson", fact.valueJson());
        payload.put("effectiveAt", fact.effectiveAt());
        payload.put("sourceHash", fact.sourceHash());
        payload.put("confidence", fact.confidence());
        payload.put("reviewState", fact.reviewState());
        payload.put("publishState", PUBLISH_STATUS_PUBLISHED);
        payload.put("currentVersion", fact.currentVersion());
        payload.put("summary", fact.summary());
        payload.put("sourceFactId", fact.id());
        payload.put("sourceVersion", fact.currentVersion());
        return payload;
    }

    private void clearCurrentByEntityAndFactKey(
            String entityType,
            String entityId,
            String factKey,
            LocalDateTime updatedAt
    ) {
        publicationSnapshotMapper.selectCurrentListByEntity(entityType, entityId).stream()
                .filter(snapshot -> factKey.equals(snapshotFactKey(snapshot)))
                .forEach(snapshot -> publicationSnapshotMapper.clearCurrentById(snapshot.getId(), updatedAt));
    }

    private String snapshotFactKey(PublicationSnapshot snapshot) {
        Object parsedSnapshot = fromJson(snapshot.getSnapshotJson());
        if (parsedSnapshot instanceof Map<?, ?> snapshotMap) {
            Object factKey = snapshotMap.get("factKey");
            if (factKey instanceof String text && StringUtils.hasText(text)) {
                return text;
            }
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, "publication snapshot is missing factKey");
    }

    private void validateFactId(Long factId) {
        if (factId == null || factId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "factId is invalid");
        }
    }

    private String requireActor(PublicationMutationContext context) {
        if (context == null || !StringUtils.hasText(context.actor())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "actor is required");
        }
        return context.actor().trim();
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private FactMutationContext factContext(PublicationMutationContext context) {
        return new FactMutationContext(
                context.actor(),
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent()
        );
    }

    private void recordAudit(
            String action,
            String targetType,
            String targetId,
            Object before,
            Object after,
            PublicationMutationContext context
    ) {
        auditLogService.record(new AuditLogRecordCommand(
                StringUtils.hasText(context.actor()) ? context.actor() : "unknown",
                action,
                targetType,
                targetId,
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent(),
                toJson(before),
                toJson(after),
                "SUCCESS"
        ));
    }

    private Object fromJson(String json) {
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize publication snapshot");
        }
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to serialize publication payload");
        }
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to hash publication snapshot");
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
