package com.worldcup.dataplatform.review.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactStateUpdateRequest;
import com.worldcup.dataplatform.fact.service.FactService;
import com.worldcup.dataplatform.review.dto.ReviewTaskCreateRequest;
import com.worldcup.dataplatform.review.dto.ReviewTaskDecisionRequest;
import com.worldcup.dataplatform.review.dto.ReviewTaskMutationContext;
import com.worldcup.dataplatform.review.dto.ReviewTaskQuery;
import com.worldcup.dataplatform.review.dto.ReviewTaskResponse;
import com.worldcup.dataplatform.review.mapper.ReviewTaskMapper;
import com.worldcup.dataplatform.review.model.ReviewTask;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ReviewTaskService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final String STATUS_NEEDS_EVIDENCE = "NEEDS_EVIDENCE";
    private static final String DECISION_APPROVE = "APPROVE";
    private static final String DECISION_REJECT = "REJECT";
    private static final String DECISION_REQUEST_EVIDENCE = "REQUEST_EVIDENCE";
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final ReviewTaskMapper reviewTaskMapper;
    private final FactService factService;
    private final AuditLogService auditLogService;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    public ReviewTaskService(
            ReviewTaskMapper reviewTaskMapper,
            FactService factService,
            AuditLogService auditLogService,
            IdGenerator idGenerator,
            ObjectMapper objectMapper
    ) {
        this.reviewTaskMapper = reviewTaskMapper;
        this.factService = factService;
        this.auditLogService = auditLogService;
        this.idGenerator = idGenerator;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ReviewTaskResponse create(ReviewTaskCreateRequest request, ReviewTaskMutationContext context) {
        validateCreateRequest(request);
        factService.findById(request.factId());
        String actor = requireActor(context);
        LocalDateTime now = LocalDateTime.now();

        ReviewTask task = new ReviewTask();
        task.setId(idGenerator.nextId());
        task.setFactId(request.factId());
        task.setAssignedTo(StringUtils.hasText(request.assignedTo()) ? request.assignedTo().trim() : actor);
        task.setStatus(STATUS_PENDING);
        task.setDecision(null);
        task.setDecisionNote(null);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        task.setResolvedAt(null);

        reviewTaskMapper.insert(task);
        ReviewTaskResponse response = ReviewTaskResponse.from(task);
        recordAudit("review:create", task.getId(), null, response, context);
        return response;
    }

    @Transactional
    public ReviewTaskResponse approve(
            Long taskId,
            ReviewTaskDecisionRequest request,
            ReviewTaskMutationContext context
    ) {
        return resolve(taskId, request, context, STATUS_APPROVED, DECISION_APPROVE, "review:approve", "APPROVED");
    }

    @Transactional
    public ReviewTaskResponse reject(
            Long taskId,
            ReviewTaskDecisionRequest request,
            ReviewTaskMutationContext context
    ) {
        return resolve(taskId, request, context, STATUS_REJECTED, DECISION_REJECT, "review:reject", "REJECTED");
    }

    @Transactional
    public ReviewTaskResponse requestEvidence(
            Long taskId,
            ReviewTaskDecisionRequest request,
            ReviewTaskMutationContext context
    ) {
        return resolve(
                taskId,
                request,
                context,
                STATUS_NEEDS_EVIDENCE,
                DECISION_REQUEST_EVIDENCE,
                "review:request-evidence",
                null
        );
    }

    public ReviewTaskResponse findById(Long taskId) {
        validateTaskId(taskId);
        return ReviewTaskResponse.from(requireTask(taskId));
    }

    public PageResult<ReviewTaskResponse> findPage(ReviewTaskQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        ReviewTaskQuery normalizedQuery = new ReviewTaskQuery(
                query.factId(),
                trimToNull(query.assignedTo()),
                trimToNull(query.status()),
                trimToNull(query.decision()),
                page,
                pageSize
        );
        int offset = (page - 1) * pageSize;
        long total = reviewTaskMapper.countByQuery(normalizedQuery);
        return PageResult.of(
                page,
                pageSize,
                total,
                reviewTaskMapper.selectPage(normalizedQuery, pageSize, offset)
                        .stream()
                        .map(ReviewTaskResponse::from)
                        .toList()
        );
    }

    private ReviewTaskResponse resolve(
            Long taskId,
            ReviewTaskDecisionRequest request,
            ReviewTaskMutationContext context,
            String status,
            String decision,
            String action,
            String targetFactReviewState
    ) {
        validateTaskId(taskId);
        requireActor(context);
        ReviewTask task = requireTask(taskId);
        if (!STATUS_PENDING.equals(task.getStatus())) {
            throw new BusinessException(ErrorCode.CONFLICT, "review task is already resolved");
        }

        ReviewTaskResponse before = ReviewTaskResponse.from(task);
        LocalDateTime now = LocalDateTime.now();
        String decisionNote = request == null ? null : trimToNull(request.decisionNote());
        task.setStatus(status);
        task.setDecision(decision);
        task.setDecisionNote(decisionNote);
        task.setUpdatedAt(now);
        task.setResolvedAt(now);

        reviewTaskMapper.update(task);
        if (targetFactReviewState != null) {
            factService.updateState(
                    task.getFactId(),
                    new FactStateUpdateRequest(targetFactReviewState, null, decisionNote),
                    factContext(context)
            );
        }

        ReviewTaskResponse after = ReviewTaskResponse.from(task);
        recordAudit(action, taskId, before, after, context);
        return after;
    }

    private ReviewTask requireTask(Long taskId) {
        ReviewTask task = reviewTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "review task not found");
        }
        return task;
    }

    private void validateCreateRequest(ReviewTaskCreateRequest request) {
        if (request.factId() == null || request.factId() < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "factId is invalid");
        }
    }

    private void validateTaskId(Long taskId) {
        if (taskId == null || taskId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "taskId is invalid");
        }
    }

    private String requireActor(ReviewTaskMutationContext context) {
        if (context == null || !StringUtils.hasText(context.actor())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "actor is required");
        }
        return context.actor().trim();
    }

    private FactMutationContext factContext(ReviewTaskMutationContext context) {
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
            Long taskId,
            ReviewTaskResponse before,
            ReviewTaskResponse after,
            ReviewTaskMutationContext context
    ) {
        auditLogService.record(new AuditLogRecordCommand(
                StringUtils.hasText(context.actor()) ? context.actor() : "unknown",
                action,
                "review_task",
                String.valueOf(taskId),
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to serialize review task payload");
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
