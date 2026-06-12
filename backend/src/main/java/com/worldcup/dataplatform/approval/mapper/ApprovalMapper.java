package com.worldcup.dataplatform.approval.mapper;

import com.worldcup.dataplatform.approval.dto.ApprovalQuery;
import com.worldcup.dataplatform.approval.model.Approval;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ApprovalMapper {

    int insert(Approval approval);

    int update(Approval approval);

    Approval selectById(@Param("id") Long id);

    long countByQuery(@Param("query") ApprovalQuery query);

    List<Approval> selectPage(
            @Param("query") ApprovalQuery query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
