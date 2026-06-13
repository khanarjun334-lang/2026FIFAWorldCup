package com.worldcup.dataplatform.publication.mapper;

import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PublicationSnapshotMapper {

    void insert(PublicationSnapshot snapshot);

    PublicationSnapshot selectById(@Param("id") Long id);

    PublicationSnapshot selectByBatchAndEntity(
            @Param("publicationBatchId") String publicationBatchId,
            @Param("entityType") String entityType,
            @Param("entityId") String entityId
    );

    PublicationSnapshot selectCurrentByEntity(
            @Param("entityType") String entityType,
            @Param("entityId") String entityId
    );

    List<PublicationSnapshot> selectByBatch(@Param("publicationBatchId") String publicationBatchId);

    int clearCurrentByEntity(
            @Param("entityType") String entityType,
            @Param("entityId") String entityId,
            @Param("updatedAt") LocalDateTime updatedAt
    );

    int setCurrent(@Param("id") Long id, @Param("updatedAt") LocalDateTime updatedAt);
}
