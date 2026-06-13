package com.worldcup.dataplatform.review.mapper;

import com.worldcup.dataplatform.review.dto.ReviewTaskQuery;
import com.worldcup.dataplatform.review.model.ReviewTask;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReviewTaskMapper {

    int insert(ReviewTask task);

    int update(ReviewTask task);

    ReviewTask selectById(@Param("id") Long id);

    long countByQuery(@Param("query") ReviewTaskQuery query);

    List<ReviewTask> selectPage(
            @Param("query") ReviewTaskQuery query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
