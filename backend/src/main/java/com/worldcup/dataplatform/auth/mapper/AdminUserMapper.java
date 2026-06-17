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

    int insert(AdminUser adminUser);

    int updateEnabled(
            @Param("id") Long id,
            @Param("enabled") Boolean enabled,
            @Param("updatedAt") LocalDateTime updatedAt
    );

    int deleteRolesByUserId(@Param("userId") Long userId);

    int insertUserRole(
            @Param("id") Long id,
            @Param("userId") Long userId,
            @Param("roleId") Long roleId,
            @Param("createdAt") LocalDateTime createdAt
    );

    long countEnabledUsersByRoleCode(@Param("roleCode") String roleCode);

    int disableByUsername(@Param("username") String username, @Param("updatedAt") LocalDateTime updatedAt);

    int updateLastLoginAt(@Param("id") Long id, @Param("lastLoginAt") LocalDateTime lastLoginAt);
}
