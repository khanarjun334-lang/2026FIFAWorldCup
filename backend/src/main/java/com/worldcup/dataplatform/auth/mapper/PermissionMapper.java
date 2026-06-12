package com.worldcup.dataplatform.auth.mapper;

import com.worldcup.dataplatform.auth.model.Permission;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PermissionMapper {

    List<Permission> selectByUserId(@Param("userId") Long userId);

    List<Permission> selectAll();
}
