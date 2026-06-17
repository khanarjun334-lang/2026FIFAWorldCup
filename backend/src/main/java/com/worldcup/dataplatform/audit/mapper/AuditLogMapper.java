package com.worldcup.dataplatform.audit.mapper;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.model.AuditLog;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuditLogMapper {

    int insert(AuditLog auditLog);

    AuditLog selectById(@Param("id") Long id);

    long countByQuery(@Param("query") AuditLogQuery query);

    List<AuditLog> selectPage(
            @Param("query") AuditLogQuery query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    List<AuditLog> selectForExport(
            @Param("query") AuditLogQuery query,
            @Param("limit") int limit
    );
}
