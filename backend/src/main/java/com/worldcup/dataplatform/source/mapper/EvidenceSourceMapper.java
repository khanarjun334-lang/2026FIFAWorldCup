package com.worldcup.dataplatform.source.mapper;

import com.worldcup.dataplatform.source.dto.SourceQuery;
import com.worldcup.dataplatform.source.model.EvidenceSource;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EvidenceSourceMapper {

    int insert(EvidenceSource source);

    int update(EvidenceSource source);

    EvidenceSource selectById(@Param("id") Long id);

    long countByQuery(@Param("query") SourceQuery query);

    List<EvidenceSource> selectPage(
            @Param("query") SourceQuery query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
