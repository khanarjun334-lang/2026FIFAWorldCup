import { apiRequest, createApiClient } from './client';

export type AdminUser = {
  id: number;
  username: string;
  displayName: string;
  roles: string[];
  permissions: string[];
};

export type LoginRequest = {
  username: string;
  password: string;
};

export type LoginResponse = {
  accessToken: string;
  tokenType: string;
  expiresAt: string;
  user: AdminUser;
};

export function createAuthApi(getToken?: () => string | null | undefined) {
  const client = createApiClient({ getToken });

  return {
    login(request: LoginRequest) {
      return apiRequest<LoginResponse>('/api/admin/auth/login', {
        body: JSON.stringify(request),
        method: 'POST'
      });
    },
    me() {
      return client.request<AdminUser>('/api/admin/auth/me');
    },
    logout() {
      return client.request<void>('/api/admin/auth/logout', {
        method: 'POST'
      });
    }
  };
}
