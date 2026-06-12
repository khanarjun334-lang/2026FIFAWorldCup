package com.worldcup.dataplatform.auth.mapper;

import com.worldcup.dataplatform.auth.model.Role;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RoleMapper {

    List<Role> selectByUserId(@Param("userId") Long userId);

    List<Role> selectAll();
}
