package com.worldcup.dataplatform.publication.mapper;

import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import com.worldcup.dataplatform.publicapi.dto.PublicSnapshotQuery;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PublicationSnapshotMapper {

    void insert(PublicationSnapshot snapshot);

    PublicationSnapshot selectById(@Param("id") Long id);

    PublicationSnapshot selectByBatchAndEntityAndFactKey(
            @Param("publicationBatchId") String publicationBatchId,
            @Param("entityType") String entityType,
            @Param("entityId") String entityId,
            @Param("factKey") String factKey
    );

    PublicationSnapshot selectCurrentByEntity(
            @Param("entityType") String entityType,
            @Param("entityId") String entityId
    );

    List<PublicationSnapshot> selectCurrentListByEntity(
            @Param("entityType") String entityType,
            @Param("entityId") String entityId
    );

    List<PublicationSnapshot> selectCurrentListByEntityType(@Param("entityType") String entityType);

    List<PublicationSnapshot> selectByBatch(@Param("publicationBatchId") String publicationBatchId);

    long countCurrentByQuery(@Param("query") PublicSnapshotQuery query);

    List<PublicationSnapshot> selectCurrentPage(
            @Param("query") PublicSnapshotQuery query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    int clearCurrentByEntity(
            @Param("entityType") String entityType,
            @Param("entityId") String entityId,
            @Param("updatedAt") LocalDateTime updatedAt
    );

    int clearCurrentByEntityAndFactKey(
            @Param("entityType") String entityType,
            @Param("entityId") String entityId,
            @Param("factKey") String factKey,
            @Param("updatedAt") LocalDateTime updatedAt
    );

    int clearCurrentById(@Param("id") Long id, @Param("updatedAt") LocalDateTime updatedAt);

    int setCurrent(@Param("id") Long id, @Param("updatedAt") LocalDateTime updatedAt);
}
