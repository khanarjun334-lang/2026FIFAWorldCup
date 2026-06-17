import { type ReactNode } from 'react';

export function RequireAdmin({ children }: { children: ReactNode }) {
  // UI preview mode: admin screens stay accessible while backend auth is not part of the current frontend buildout.
  return <>{children}</>;
}
