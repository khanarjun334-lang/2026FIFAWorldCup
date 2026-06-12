package com.worldcup.dataplatform.rule.controller;

import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import com.worldcup.dataplatform.rule.dto.RuleCreateRequest;
import com.worldcup.dataplatform.rule.dto.RuleEnableRequest;
import com.worldcup.dataplatform.rule.dto.RuleMutationContext;
import com.worldcup.dataplatform.rule.dto.RuleQuery;
import com.worldcup.dataplatform.rule.dto.RuleResponse;
import com.worldcup.dataplatform.rule.dto.RuleUpdateRequest;
import com.worldcup.dataplatform.rule.service.RuleService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RuleController {

    private final RuleService ruleService;

    public RuleController(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping("/api/admin/rules")
    public ApiResponse<PageResult<RuleResponse>> findRules(
            @RequestParam(required = false) String ruleType,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(ruleService.findPage(new RuleQuery(ruleType, enabled, keyword, page, pageSize)));
    }

    @GetMapping("/api/admin/rules/{ruleId}")
    public ApiResponse<RuleResponse> findRule(@PathVariable Long ruleId) {
        return ApiResponse.ok(ruleService.findById(ruleId));
    }

    @PostMapping("/api/admin/rules")
    public ApiResponse<RuleResponse> createRule(
            @Valid @RequestBody RuleCreateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(ruleService.create(request, mutationContext(servletRequest)));
    }

    @PutMapping("/api/admin/rules/{ruleId}")
    public ApiResponse<RuleResponse> updateRule(
            @PathVariable Long ruleId,
            @Valid @RequestBody RuleUpdateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(ruleService.update(ruleId, request, mutationContext(servletRequest)));
    }

    @PatchMapping("/api/admin/rules/{ruleId}/enabled")
    public ApiResponse<RuleResponse> setEnabled(
            @PathVariable Long ruleId,
            @Valid @RequestBody RuleEnableRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(ruleService.setEnabled(ruleId, request.enabled(), mutationContext(servletRequest)));
    }

    private RuleMutationContext mutationContext(HttpServletRequest request) {
        CurrentAdminUserResponse currentUser = AdminUserContext.current();
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        return new RuleMutationContext(
                currentUser.username(),
                TraceIdHolder.current(),
                TraceIdHolder.current(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );
    }
}
