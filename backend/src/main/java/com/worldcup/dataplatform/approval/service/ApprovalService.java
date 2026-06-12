package com.worldcup.dataplatform.approval.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.approval.dto.ApprovalCreateRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalDecisionRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalMutationContext;
import com.worldcup.dataplatform.approval.dto.ApprovalQuery;
import com.worldcup.dataplatform.approval.dto.ApprovalResponse;
import com.worldcup.dataplatform.approval.mapper.ApprovalMapper;
import com.worldcup.dataplatform.approval.model.Approval;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import com.worldcup.dataplatform.common.pagination.PageResult;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ApprovalService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final ApprovalMapper approvalMapper;
    private final AuditLogService auditLogService;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    public ApprovalService(
            ApprovalMapper approvalMapper,
            AuditLogService auditLogService,
            IdGenerator idGenerator,
            ObjectMapper objectMapper
    ) {
        this.approvalMapper = approvalMapper;
        this.auditLogService = auditLogService;
        this.idGenerator = idGenerator;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ApprovalResponse create(ApprovalCreateRequest request, ApprovalMutationContext context) {
        validateText(request.approvalType(), "approvalType is required");
        validateText(request.targetType(), "targetType is required");
        validateText(request.targetId(), "targetId is required");
        String actor = requireActor(context);
        LocalDateTime now = LocalDateTime.now();

        Approval approval = new Approval();
        approval.setId(idGenerator.nextId());
        approval.setApprovalType(request.approvalType().trim());
        approval.setTargetType(request.targetType().trim());
        approval.setTargetId(request.targetId().trim());
        approval.setRequestedBy(actor);
        approval.setStatus(STATUS_PENDING);
        approval.setReason(trimToNull(request.reason()));
        approval.setCreatedAt(now);
        approval.setUpdatedAt(now);

        approvalMapper.insert(approval);
        ApprovalResponse response = ApprovalResponse.from(approval);
        recordAudit("approval:create", approval.getId(), null, response, context);
        return response;
    }

    @Transactional
    public ApprovalResponse approve(Long approvalId, ApprovalDecisionRequest request, ApprovalMutationContext context) {
        return resolve(approvalId, request, context, STATUS_APPROVED, "approval:approve");
    }

    @Transactional
    public ApprovalResponse reject(Long approvalId, ApprovalDecisionRequest request, ApprovalMutationContext context) {
        return resolve(approvalId, request, context, STATUS_REJECTED, "approval:reject");
    }

    public ApprovalResponse findById(Long approvalId) {
        validateApprovalId(approvalId);
        return ApprovalResponse.from(requireApproval(approvalId));
    }

    public PageResult<ApprovalResponse> findPage(ApprovalQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        ApprovalQuery normalizedQuery = new ApprovalQuery(
                trimToNull(query.approvalType()),
                trimToNull(query.targetType()),
                trimToNull(query.targetId()),
                trimToNull(query.status()),
                trimToNull(query.requestedBy()),
                trimToNull(query.approvedBy()),
                page,
                pageSize
        );
        int offset = (page - 1) * pageSize;
        long total = approvalMapper.countByQuery(normalizedQuery);

        return PageResult.of(
                page,
                pageSize,
                total,
                approvalMapper.selectPage(normalizedQuery, pageSize, offset)
                        .stream()
                        .map(ApprovalResponse::from)
                        .toList()
        );
    }

    private ApprovalResponse resolve(
            Long approvalId,
            ApprovalDecisionRequest request,
            ApprovalMutationContext context,
            String status,
            String action
    ) {
        validateApprovalId(approvalId);
        String actor = requireActor(context);
        Approval approval = requireApproval(approvalId);
        if (!STATUS_PENDING.equals(approval.getStatus())) {
            throw new BusinessException(ErrorCode.CONFLICT, "approval is already resolved");
        }

        ApprovalResponse before = ApprovalResponse.from(approval);
        LocalDateTime now = LocalDateTime.now();
        approval.setStatus(status);
        approval.setApprovedBy(actor);
        String decisionReason = trimToNull(request.reason());
        if (decisionReason != null) {
            approval.setReason(decisionReason);
        }
        approval.setUpdatedAt(now);
        approval.setResolvedAt(now);

        approvalMapper.update(approval);
        ApprovalResponse after = ApprovalResponse.from(approval);
        recordAudit(action, approvalId, before, after, context);
        return after;
    }

    private Approval requireApproval(Long approvalId) {
        Approval approval = approvalMapper.selectById(approvalId);
        if (approval == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "approval not found");
        }
        return approval;
    }

    private void validateApprovalId(Long approvalId) {
        if (approvalId == null || approvalId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "approvalId is invalid");
        }
    }

    private String requireActor(ApprovalMutationContext context) {
        if (context == null || !StringUtils.hasText(context.actor())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "actor is required");
        }
        return context.actor().trim();
    }

    private void validateText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, message);
        }
    }

    private void recordAudit(
            String action,
            Long approvalId,
            ApprovalResponse before,
            ApprovalResponse after,
            ApprovalMutationContext context
    ) {
        auditLogService.record(new AuditLogRecordCommand(
                StringUtils.hasText(context.actor()) ? context.actor() : "unknown",
                action,
                "approval",
                String.valueOf(approvalId),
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to serialize approval payload");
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
