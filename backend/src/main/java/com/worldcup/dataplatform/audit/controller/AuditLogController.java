package com.worldcup.dataplatform.audit.controller;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.dto.AuditLogResponse;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.pagination.PageResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping("/api/admin/audit-logs")
    public ApiResponse<PageResult<AuditLogResponse>> findAuditLogs(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) String targetId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(auditLogService.findPage(
                new AuditLogQuery(actor, action, targetType, targetId, page, pageSize)
        ));
    }
}
