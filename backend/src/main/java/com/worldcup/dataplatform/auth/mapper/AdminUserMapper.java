package com.worldcup.dataplatform.auth.mapper;

import com.worldcup.dataplatform.auth.model.AdminUser;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AdminUserMapper {

    AdminUser selectByUsername(@Param("username") String username);

    AdminUser selectById(@Param("id") Long id);

    List<AdminUser> selectAll();

    int disableByUsername(@Param("username") String username, @Param("updatedAt") LocalDateTime updatedAt);

    int updateLastLoginAt(@Param("id") Long id, @Param("lastLoginAt") LocalDateTime lastLoginAt);
}
