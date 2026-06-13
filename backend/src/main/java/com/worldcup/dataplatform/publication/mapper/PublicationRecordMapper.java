package com.worldcup.dataplatform.publication.mapper;

import com.worldcup.dataplatform.publication.dto.PublicationQuery;
import com.worldcup.dataplatform.publication.model.PublicationRecord;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PublicationRecordMapper {

    void insert(PublicationRecord record);

    PublicationRecord selectById(@Param("id") Long id);

    long countByQuery(@Param("query") PublicationQuery query);

    List<PublicationRecord> selectPage(
            @Param("query") PublicationQuery query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
