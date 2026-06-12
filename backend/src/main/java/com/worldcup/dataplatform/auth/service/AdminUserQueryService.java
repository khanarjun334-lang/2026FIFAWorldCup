package com.worldcup.dataplatform.auth.service;

import com.worldcup.dataplatform.auth.dto.AdminUserListItemResponse;
import com.worldcup.dataplatform.auth.mapper.AdminUserMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AdminUserQueryService {

    private final AdminUserMapper adminUserMapper;

    public AdminUserQueryService(AdminUserMapper adminUserMapper) {
        this.adminUserMapper = adminUserMapper;
    }

    public List<AdminUserListItemResponse> findAll() {
        return adminUserMapper.selectAll()
                .stream()
                .map(user -> new AdminUserListItemResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getDisplayName(),
                        user.getEnabled()
                ))
                .toList();
    }
}
