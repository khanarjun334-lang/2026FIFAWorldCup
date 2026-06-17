package com.worldcup.dataplatform.audit.controller;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.dto.AuditLogResponse;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.pagination.PageResult;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    @GetMapping("/api/admin/audit-logs/export")
    public ResponseEntity<String> exportAuditLogs(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) String targetId
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"audit-logs.csv\"")
                .body(auditLogService.exportCsv(new AuditLogQuery(
                        actor,
                        action,
                        targetType,
                        targetId,
                        null,
                        null
                )));
    }

    @GetMapping("/api/admin/audit-logs/{auditLogId}")
    public ApiResponse<AuditLogResponse> findAuditLog(@PathVariable Long auditLogId) {
        return ApiResponse.ok(auditLogService.findById(auditLogId));
    }
}
