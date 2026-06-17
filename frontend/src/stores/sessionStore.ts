import { create } from 'zustand';
import { createJSONStorage, persist } from 'zustand/middleware';
import { type AdminUser, type LoginResponse } from '../api/auth';

type SessionState = {
  accessToken: string | null;
  expiresAt: string | null;
  tokenType: string;
  user: AdminUser | null;
  hasPermission: (permission: string) => boolean;
  isAuthenticated: () => boolean;
  logout: () => void;
  setSession: (session: LoginResponse) => void;
};

export const useSessionStore = create<SessionState>()(
  persist(
    (set, get) => ({
      accessToken: null,
      expiresAt: null,
      tokenType: 'Bearer',
      user: null,
      hasPermission: (permission: string) => {
        return get().user?.permissions.includes(permission) ?? false;
      },
      isAuthenticated: () => {
        return Boolean(get().accessToken && get().user);
      },
      logout: () => {
        set({
          accessToken: null,
          expiresAt: null,
          tokenType: 'Bearer',
          user: null
        });
      },
      setSession: (session: LoginResponse) => {
        set({
          accessToken: session.accessToken,
          expiresAt: session.expiresAt,
          tokenType: session.tokenType,
          user: session.user
        });
      }
    }),
    {
      name: 'world-cup-admin-session',
      partialize: (state) => ({
        accessToken: state.accessToken,
        expiresAt: state.expiresAt,
        tokenType: state.tokenType,
        user: state.user
      }),
      storage: createJSONStorage(() => localStorage)
    }
  )
);
