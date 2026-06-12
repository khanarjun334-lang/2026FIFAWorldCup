package com.worldcup.dataplatform.sync.mapper;

import com.worldcup.dataplatform.sync.dto.SyncJobQuery;
import com.worldcup.dataplatform.sync.model.SyncJob;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SyncJobMapper {

    int insert(SyncJob syncJob);

    int update(SyncJob syncJob);

    SyncJob selectById(@Param("id") Long id);

    SyncJob selectByIdempotencyKey(@Param("idempotencyKey") String idempotencyKey);

    long countByQuery(@Param("query") SyncJobQuery query);

    List<SyncJob> selectPage(
            @Param("query") SyncJobQuery query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
