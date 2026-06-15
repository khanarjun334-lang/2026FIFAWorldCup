import { Bell, Search, Trophy, UploadCloud } from 'lucide-react';
import { type ReactNode } from 'react';
import { Link, NavLink } from 'react-router-dom';
import heroImage from '../assets/world-cup-hero.png';
import { Button } from '../components/ui/Button';
import { StatusBadge } from '../components/ui/StatusBadge';
import { adminRoutes } from '../data/platformContent';
import { useSessionStore } from '../stores/sessionStore';

export function AdminLayout({ children }: { children: ReactNode }) {
  const session = useSessionStore();

  return (
    <div className="admin-shell admin-shell-designed" data-testid="admin-ops-shell">
      <aside className="admin-sidebar" aria-label="Admin navigation">
        <Link className="admin-brand" to="/admin">
          <Trophy size={34} aria-hidden="true" />
          <span>
            World Cup 2026
            <small>Data Operations</small>
          </span>
        </Link>
        <nav className="admin-nav" aria-label="Admin sections">
          {adminRoutes.map((route) => {
            const Icon = route.icon;
            return (
              <NavLink key={route.path} to={route.path} end={route.end}>
                <Icon size={18} aria-hidden="true" />
                <span>{route.label}</span>
                {route.label === 'Reviews' && <b>24</b>}
                {route.label === 'Conflicts' && <b className="danger-count">7</b>}
              </NavLink>
            );
          })}
        </nav>
        <div className="admin-system-card">
          <h3>System Status</h3>
          <StatusBadge tone="success">All Systems Operational</StatusBadge>
          <p>Latency <strong>148ms</strong></p>
          <p>Ingestion Rate <strong>2.4K/s</strong></p>
          {session.user && <p>Signed in as {session.user.displayName}</p>}
        </div>
      </aside>
      <section className="admin-workspace">
        <header
          className="admin-topbar"
          data-testid="admin-stadium-topbar"
          style={{ backgroundImage: `linear-gradient(90deg, rgba(4, 16, 31, 0.98), rgba(6, 26, 53, 0.82)), url(${heroImage})` }}
        >
          <div>
            <p className="eyebrow">2026 FIFA World Cup</p>
            <span>Monitor data quality, verify facts, and publish trusted football intelligence.</span>
          </div>
          <div className="admin-topbar-actions">
            <div className="admin-search">
              <Search size={16} aria-hidden="true" />
              <span>Search facts, matches, teams...</span>
            </div>
            <Bell size={20} aria-hidden="true" />
            <div className="admin-user-chip">
              <span>Alex Morgan</span>
              <small>Data Admin</small>
            </div>
            <Button variant="secondary" icon={UploadCloud}>Export Report</Button>
          </div>
        </header>
        <main className="admin-main">{children}</main>
      </section>
    </div>
  );
}
