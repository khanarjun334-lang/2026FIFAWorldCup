package com.worldcup.dataplatform.rule.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.rule.dto.RuleCreateRequest;
import com.worldcup.dataplatform.rule.dto.RuleMutationContext;
import com.worldcup.dataplatform.rule.dto.RuleQuery;
import com.worldcup.dataplatform.rule.dto.RuleResponse;
import com.worldcup.dataplatform.rule.dto.RuleUpdateRequest;
import com.worldcup.dataplatform.rule.mapper.SystemRuleMapper;
import com.worldcup.dataplatform.rule.model.SystemRule;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class RuleService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final SystemRuleMapper systemRuleMapper;
    private final AuditLogService auditLogService;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    public RuleService(
            SystemRuleMapper systemRuleMapper,
            AuditLogService auditLogService,
            IdGenerator idGenerator,
            ObjectMapper objectMapper
    ) {
        this.systemRuleMapper = systemRuleMapper;
        this.auditLogService = auditLogService;
        this.idGenerator = idGenerator;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public RuleResponse create(RuleCreateRequest request, RuleMutationContext context) {
        validateCreateRequest(request);
        String ruleCode = request.ruleCode().trim();
        if (systemRuleMapper.selectByRuleCode(ruleCode) != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "rule code already exists");
        }

        LocalDateTime now = LocalDateTime.now();
        SystemRule rule = new SystemRule();
        rule.setId(idGenerator.nextId());
        rule.setRuleCode(ruleCode);
        rule.setRuleName(request.ruleName().trim());
        rule.setRuleType(request.ruleType().trim());
        rule.setRuleConfig(toJson(request.ruleConfig()));
        rule.setVersion(1);
        rule.setEnabled(request.enabled() == null || request.enabled());
        rule.setCreatedAt(now);
        rule.setUpdatedAt(now);

        systemRuleMapper.insert(rule);
        RuleResponse response = toResponse(rule);
        recordAudit("rule:create", rule.getId(), null, response, context);
        return response;
    }

    @Transactional
    public RuleResponse update(Long ruleId, RuleUpdateRequest request, RuleMutationContext context) {
        validateRuleId(ruleId);
        validateUpdateRequest(request);
        SystemRule existing = requireRule(ruleId);
        RuleResponse before = toResponse(existing);

        existing.setRuleName(request.ruleName().trim());
        existing.setRuleType(request.ruleType().trim());
        existing.setRuleConfig(toJson(request.ruleConfig()));
        existing.setEnabled(request.enabled() == null ? existing.getEnabled() : request.enabled());
        existing.setVersion(nextVersion(existing.getVersion()));
        existing.setUpdatedAt(LocalDateTime.now());

        systemRuleMapper.update(existing);
        RuleResponse after = toResponse(existing);
        recordAudit("rule:update", ruleId, before, after, context);
        return after;
    }

    @Transactional
    public RuleResponse setEnabled(Long ruleId, boolean enabled, RuleMutationContext context) {
        validateRuleId(ruleId);
        SystemRule existing = requireRule(ruleId);
        RuleResponse before = toResponse(existing);

        existing.setEnabled(enabled);
        existing.setVersion(nextVersion(existing.getVersion()));
        existing.setUpdatedAt(LocalDateTime.now());

        systemRuleMapper.update(existing);
        RuleResponse after = toResponse(existing);
        recordAudit(enabled ? "rule:enable" : "rule:disable", ruleId, before, after, context);
        return after;
    }

    public RuleResponse findById(Long ruleId) {
        validateRuleId(ruleId);
        return toResponse(requireRule(ruleId));
    }

    public PageResult<RuleResponse> findPage(RuleQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        RuleQuery normalizedQuery = new RuleQuery(
                trimToNull(query.ruleType()),
                query.enabled(),
                trimToNull(query.keyword()),
                page,
                pageSize
        );
        int offset = (page - 1) * pageSize;
        long total = systemRuleMapper.countByQuery(normalizedQuery);
        return PageResult.of(
                page,
                pageSize,
                total,
                systemRuleMapper.selectPage(normalizedQuery, pageSize, offset)
                        .stream()
                        .map(this::toResponse)
                        .toList()
        );
    }

    private SystemRule requireRule(Long ruleId) {
        SystemRule rule = systemRuleMapper.selectById(ruleId);
        if (rule == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "rule not found");
        }
        return rule;
    }

    private void validateCreateRequest(RuleCreateRequest request) {
        if (!StringUtils.hasText(request.ruleCode())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "ruleCode is required");
        }
        validateRuleFields(request.ruleName(), request.ruleType(), request.ruleConfig());
    }

    private void validateUpdateRequest(RuleUpdateRequest request) {
        validateRuleFields(request.ruleName(), request.ruleType(), request.ruleConfig());
    }

    private void validateRuleFields(String ruleName, String ruleType, Object ruleConfig) {
        if (!StringUtils.hasText(ruleName)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "ruleName is required");
        }
        if (!StringUtils.hasText(ruleType)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "ruleType is required");
        }
        if (ruleConfig == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "ruleConfig is required");
        }
    }

    private void validateRuleId(Long ruleId) {
        if (ruleId == null || ruleId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "ruleId is invalid");
        }
    }

    private RuleResponse toResponse(SystemRule rule) {
        return RuleResponse.from(rule, fromJson(rule.getRuleConfig()));
    }

    private Object fromJson(String json) {
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize rule config");
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to serialize rule config");
        }
    }

    private void recordAudit(
            String action,
            Long ruleId,
            RuleResponse before,
            RuleResponse after,
            RuleMutationContext context
    ) {
        auditLogService.record(new AuditLogRecordCommand(
                StringUtils.hasText(context.actor()) ? context.actor() : "unknown",
                action,
                "rule",
                String.valueOf(ruleId),
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent(),
                before == null ? null : toJson(before),
                after == null ? null : toJson(after),
                "SUCCESS"
        ));
    }

    private int nextVersion(Integer currentVersion) {
        if (currentVersion == null || currentVersion < 1) {
            return 1;
        }
        return currentVersion + 1;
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
