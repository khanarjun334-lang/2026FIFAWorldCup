import { Bell, Bookmark, ChevronDown, Search, Trophy } from 'lucide-react';
import { type ReactNode } from 'react';
import { Link, NavLink } from 'react-router-dom';
import { publicRoutes } from '../data/platformContent';

export function PublicLayout({
  children,
  mainClassName
}: {
  children: ReactNode;
  mainClassName?: string;
}) {
  return (
    <div className="public-shell public-shell-designed">
      <header className="public-topbar" aria-label="World Cup 2026 public navigation">
        <Link className="public-brand" to="/">
          <Trophy size={30} aria-hidden="true" />
          <span>World Cup 2026</span>
        </Link>
        <nav className="public-nav" aria-label="Public navigation">
          {publicRoutes.map((route) => (
            <NavLink key={route.path} to={route.path} end={route.end}>
              {route.label}
            </NavLink>
          ))}
        </nav>
        <div className="public-topbar-actions">
          <div className="public-search" aria-label="Search placeholder">
            <Search size={16} aria-hidden="true" />
            <span>Search players, teams, matches...</span>
          </div>
          <Bell size={20} aria-hidden="true" />
          <Bookmark size={20} aria-hidden="true" />
          <div className="public-user-chip">
            <span>Scout Pro</span>
            <ChevronDown size={14} aria-hidden="true" />
          </div>
        </div>
      </header>
      <main className={['public-main', mainClassName].filter(Boolean).join(' ')}>{children}</main>
    </div>
  );
}
