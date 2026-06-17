package com.worldcup.dataplatform.fact.mapper;

import com.worldcup.dataplatform.fact.dto.FactQuery;
import com.worldcup.dataplatform.fact.model.Fact;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FactMapper {

    int insert(Fact fact);

    int updateState(Fact fact);

    Fact selectById(@Param("id") Long id);

    List<Fact> selectByEntity(
            @Param("entityType") String entityType,
            @Param("entityId") String entityId
    );

    long countByQuery(@Param("query") FactQuery query);

    long countEntitiesByType(
            @Param("entityType") String entityType,
            @Param("keyword") String keyword
    );

    List<Fact> selectEntityPage(
            @Param("entityType") String entityType,
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    List<Fact> selectPage(
            @Param("query") FactQuery query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
