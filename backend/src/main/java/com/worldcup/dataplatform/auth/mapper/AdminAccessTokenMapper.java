package com.worldcup.dataplatform.auth.mapper;

import com.worldcup.dataplatform.auth.model.AdminAccessToken;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AdminAccessTokenMapper {

    int insert(AdminAccessToken token);

    AdminAccessToken selectActiveByHash(@Param("tokenHash") String tokenHash, @Param("now") LocalDateTime now);

    int revokeByHash(@Param("tokenHash") String tokenHash, @Param("revokedAt") LocalDateTime revokedAt);
}
