package com.worldcup.dataplatform.auth.security;

import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;

public final class AdminUserContext {

    private static final ThreadLocal<CurrentAdminUserResponse> CURRENT_USER = new ThreadLocal<>();

    private AdminUserContext() {
    }

    public static void set(CurrentAdminUserResponse user) {
        CURRENT_USER.set(user);
    }

    public static CurrentAdminUserResponse current() {
        return CURRENT_USER.get();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
