package com.worldcup.dataplatform.evidence.controller;

import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import com.worldcup.dataplatform.evidence.dto.EvidenceConflictRequest;
import com.worldcup.dataplatform.evidence.dto.EvidenceCreateRequest;
import com.worldcup.dataplatform.evidence.dto.EvidenceMutationContext;
import com.worldcup.dataplatform.evidence.dto.EvidenceQuery;
import com.worldcup.dataplatform.evidence.dto.EvidenceResponse;
import com.worldcup.dataplatform.evidence.service.EvidenceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EvidenceController {

    private final EvidenceService evidenceService;

    public EvidenceController(EvidenceService evidenceService) {
        this.evidenceService = evidenceService;
    }

    @GetMapping("/api/admin/evidences")
    public ApiResponse<PageResult<EvidenceResponse>> findEvidences(
            @RequestParam(required = false) Long factId,
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) Boolean conflict,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(evidenceService.findPage(new EvidenceQuery(
                factId,
                sourceId,
                conflict,
                keyword,
                page,
                pageSize
        )));
    }

    @GetMapping("/api/admin/evidences/conflicts")
    public ApiResponse<PageResult<EvidenceResponse>> findConflictEvidences(
            @RequestParam(required = false) Long factId,
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(evidenceService.findPage(new EvidenceQuery(
                factId,
                sourceId,
                true,
                keyword,
                page,
                pageSize
        )));
    }

    @GetMapping("/api/admin/evidences/{evidenceId}")
    public ApiResponse<EvidenceResponse> findEvidence(@PathVariable Long evidenceId) {
        return ApiResponse.ok(evidenceService.findById(evidenceId));
    }

    @PostMapping("/api/admin/facts/{factId}/evidences")
    public ApiResponse<EvidenceResponse> addEvidence(
            @PathVariable Long factId,
            @Valid @RequestBody EvidenceCreateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(evidenceService.addToFact(factId, request, mutationContext(servletRequest)));
    }

    @GetMapping("/api/admin/facts/{factId}/evidences")
    public ApiResponse<PageResult<EvidenceResponse>> findFactEvidences(
            @PathVariable Long factId,
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) Boolean conflict,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(evidenceService.findPage(new EvidenceQuery(
                factId,
                sourceId,
                conflict,
                keyword,
                page,
                pageSize
        )));
    }

    @PutMapping("/api/admin/evidences/{evidenceId}/conflict")
    public ApiResponse<EvidenceResponse> setConflict(
            @PathVariable Long evidenceId,
            @Valid @RequestBody EvidenceConflictRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(evidenceService.setConflict(
                evidenceId,
                request.conflict(),
                mutationContext(servletRequest)
        ));
    }

    private EvidenceMutationContext mutationContext(HttpServletRequest request) {
        CurrentAdminUserResponse currentUser = AdminUserContext.current();
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        return new EvidenceMutationContext(
                currentUser.username(),
                TraceIdHolder.current(),
                TraceIdHolder.current(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );
    }
}
