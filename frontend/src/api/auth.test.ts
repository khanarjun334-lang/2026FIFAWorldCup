import { afterEach, describe, expect, it, vi } from 'vitest';
import { createAuthApi } from './auth';

const originalFetch = globalThis.fetch;

afterEach(() => {
  globalThis.fetch = originalFetch;
  vi.restoreAllMocks();
});
describe('auth api', () => {
  it('logs in and returns token with current user permissions', async () => {
    globalThis.fetch = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({
        success: true,
        code: '0',
        message: 'ok',
        data: {
          accessToken: 'token-1',
          tokenType: 'Bearer',
          expiresAt: '2026-06-15T12:00:00',
          user: {
            id: 1,
            username: 'admin',
            displayName: 'Admin User',
            roles: ['SUPER_ADMIN'],
            permissions: ['review:read']
          }
        },
        traceId: 'trace-login'
      }), { status: 200, headers: { 'Content-Type': 'application/json' } })
    );

    const api = createAuthApi();
    const result = await api.login({ username: 'admin', password: 'secret' });

    expect(result.accessToken).toBe('token-1');
    expect(result.user.permissions).toContain('review:read');
    expect(globalThis.fetch).toHaveBeenCalledWith('/api/admin/auth/login', expect.objectContaining({
      body: JSON.stringify({ username: 'admin', password: 'secret' }),
      method: 'POST'
    }));
  });

  it('loads current user with the configured admin token', async () => {
    const fetchSpy = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({
        success: true,
        code: '0',
        message: 'ok',
        data: {
          id: 1,
          username: 'admin',
          displayName: 'Admin User',
          roles: ['SUPER_ADMIN'],
          permissions: ['audit:read']
        },
        traceId: 'trace-me'
      }), { status: 200, headers: { 'Content-Type': 'application/json' } })
    );
    globalThis.fetch = fetchSpy;

    const api = createAuthApi(() => 'token-1');
    const result = await api.me();

    expect(result.username).toBe('admin');
    expect(fetchSpy).toHaveBeenCalledWith('/api/admin/auth/me', expect.objectContaining({
      headers: expect.objectContaining({ Authorization: 'Bearer token-1' })
    }));
  });
});
