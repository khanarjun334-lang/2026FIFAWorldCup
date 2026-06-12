package com.worldcup.dataplatform.evidence.mapper;

import com.worldcup.dataplatform.evidence.dto.EvidenceQuery;
import com.worldcup.dataplatform.evidence.model.Evidence;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EvidenceMapper {

    int insert(Evidence evidence);

    int updateConflict(Evidence evidence);

    Evidence selectById(@Param("id") Long id);

    long countByQuery(@Param("query") EvidenceQuery query);

    List<Evidence> selectPage(
            @Param("query") EvidenceQuery query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
