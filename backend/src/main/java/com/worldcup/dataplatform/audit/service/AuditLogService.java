package com.worldcup.dataplatform.audit.service;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.dto.AuditLogResponse;
import com.worldcup.dataplatform.audit.mapper.AuditLogMapper;
import com.worldcup.dataplatform.audit.model.AuditLog;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import com.worldcup.dataplatform.common.pagination.PageResult;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuditLogService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_EXPORT_ROWS = 1000;
    private static final String CSV_HEADER = "id,actor,action,targetType,targetId,requestId,traceId,ipAddress,userAgent,beforeData,afterData,result,createdAt";

    private final AuditLogMapper auditLogMapper;
    private final IdGenerator idGenerator;

    public AuditLogService(AuditLogMapper auditLogMapper, IdGenerator idGenerator) {
        this.auditLogMapper = auditLogMapper;
        this.idGenerator = idGenerator;
    }

    @Transactional
    public AuditLogResponse record(AuditLogRecordCommand command) {
        validateRecordCommand(command);

        AuditLog auditLog = new AuditLog();
        auditLog.setId(idGenerator.nextId());
        auditLog.setActor(command.actor().trim());
        auditLog.setAction(command.action().trim());
        auditLog.setTargetType(trimToNull(command.targetType()));
        auditLog.setTargetId(trimToNull(command.targetId()));
        auditLog.setRequestId(trimToNull(command.requestId()));
        auditLog.setTraceId(trimToNull(command.traceId()));
        auditLog.setIpAddress(trimToNull(command.ipAddress()));
        auditLog.setUserAgent(trimToNull(command.userAgent()));
        auditLog.setBeforeData(command.beforeData());
        auditLog.setAfterData(command.afterData());
        auditLog.setResult(command.result().trim());
        auditLog.setCreatedAt(LocalDateTime.now());

        auditLogMapper.insert(auditLog);
        return AuditLogResponse.from(auditLog);
    }

    public AuditLogResponse findById(Long auditLogId) {
        validateAuditLogId(auditLogId);
        AuditLog auditLog = auditLogMapper.selectById(auditLogId);
        if (auditLog == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "audit log not found");
        }
        return AuditLogResponse.from(auditLog);
    }

    public PageResult<AuditLogResponse> findPage(AuditLogQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        AuditLogQuery normalizedQuery = new AuditLogQuery(
                trimToNull(query.actor()),
                trimToNull(query.action()),
                trimToNull(query.targetType()),
                trimToNull(query.targetId()),
                page,
                pageSize
        );
        int offset = (page - 1) * pageSize;
        long total = auditLogMapper.countByQuery(normalizedQuery);

        return PageResult.of(
                page,
                pageSize,
                total,
                auditLogMapper.selectPage(normalizedQuery, pageSize, offset)
                        .stream()
                        .map(AuditLogResponse::from)
                        .toList()
        );
    }

    public String exportCsv(AuditLogQuery query) {
        AuditLogQuery normalizedQuery = new AuditLogQuery(
                trimToNull(query.actor()),
                trimToNull(query.action()),
                trimToNull(query.targetType()),
                trimToNull(query.targetId()),
                DEFAULT_PAGE,
                MAX_EXPORT_ROWS
        );
        StringBuilder csv = new StringBuilder(CSV_HEADER).append('\n');
        for (AuditLog auditLog : auditLogMapper.selectForExport(normalizedQuery, MAX_EXPORT_ROWS)) {
            appendCsvRow(csv, auditLog);
        }
        return csv.toString();
    }

    private void validateRecordCommand(AuditLogRecordCommand command) {
        if (!StringUtils.hasText(command.actor())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "actor is required");
        }
        if (!StringUtils.hasText(command.action())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "action is required");
        }
        if (!StringUtils.hasText(command.result())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "result is required");
        }
    }

    private void validateAuditLogId(Long auditLogId) {
        if (auditLogId == null || auditLogId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "auditLogId is invalid");
        }
    }

    private void appendCsvRow(StringBuilder csv, AuditLog auditLog) {
        appendCsvField(csv, auditLog.getId());
        appendCsvField(csv, auditLog.getActor());
        appendCsvField(csv, auditLog.getAction());
        appendCsvField(csv, auditLog.getTargetType());
        appendCsvField(csv, auditLog.getTargetId());
        appendCsvField(csv, auditLog.getRequestId());
        appendCsvField(csv, auditLog.getTraceId());
        appendCsvField(csv, auditLog.getIpAddress());
        appendCsvField(csv, auditLog.getUserAgent());
        appendCsvField(csv, auditLog.getBeforeData());
        appendCsvField(csv, auditLog.getAfterData());
        appendCsvField(csv, auditLog.getResult());
        appendCsvField(csv, auditLog.getCreatedAt());
        csv.setCharAt(csv.length() - 1, '\n');
    }

    private void appendCsvField(StringBuilder csv, Object value) {
        if (value == null) {
            csv.append(',');
            return;
        }
        String text = String.valueOf(value);
        boolean mustQuote = text.contains(",")
                || text.contains("\"")
                || text.contains("\n")
                || text.contains("\r");
        if (mustQuote) {
            csv.append('"').append(text.replace("\"", "\"\"")).append('"');
        } else {
            csv.append(text);
        }
        csv.append(',');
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
