import { beforeEach, describe, expect, it } from 'vitest';
import { useSessionStore } from './sessionStore';

const user = {
  id: 1,
  username: 'admin',
  displayName: 'Admin User',
  roles: ['SUPER_ADMIN'],
  permissions: ['publication:read']
};

describe('session store', () => {
  beforeEach(() => {
    localStorage.clear();
    useSessionStore.getState().logout();
  });

  it('stores login session and exposes permission checks', () => {
    useSessionStore.getState().setSession({
      accessToken: 'token-1',
      tokenType: 'Bearer',
      expiresAt: '2026-06-15T12:00:00',
      user
    });

    expect(useSessionStore.getState().isAuthenticated()).toBe(true);
    expect(useSessionStore.getState().hasPermission('publication:read')).toBe(true);
    expect(useSessionStore.getState().hasPermission('publication:write')).toBe(false);
  });

  it('clears token and user on logout', () => {
    useSessionStore.getState().setSession({
      accessToken: 'token-1',
      tokenType: 'Bearer',
      expiresAt: '2026-06-15T12:00:00',
      user
    });

    useSessionStore.getState().logout();

    expect(useSessionStore.getState().accessToken).toBeNull();
    expect(useSessionStore.getState().user).toBeNull();
    expect(useSessionStore.getState().isAuthenticated()).toBe(false);
  });

  it('persists login session so admin refresh keeps authentication', () => {
    useSessionStore.getState().setSession({
      accessToken: 'token-1',
      tokenType: 'Bearer',
      expiresAt: '2026-06-15T12:00:00',
      user
    });

    expect(localStorage.getItem('world-cup-admin-session')).toContain('token-1');
  });
});
