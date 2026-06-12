import { Activity, CalendarDays, Database, ShieldCheck, Users } from 'lucide-react';
import { Link, Route, Routes } from 'react-router-dom';

const publicRoutes = [
  { path: '/', label: 'Home', description: 'Tournament overview and trusted published facts.' },
  { path: '/competitions/1', label: 'Competition', description: 'Competition structure, schedule, teams, and verified updates.' },
  { path: '/teams/10', label: 'Team', description: 'Team profile, squad, key players, and published evidence summary.' },
  { path: '/players/100', label: 'Player', description: 'Player profile, ability radar placeholder, and evidence summary.' },
  { path: '/matches', label: 'Matches', description: 'Schedule list with date, stage, team, and status filters.' }
];

const adminRoutes = [
  { path: '/admin', label: 'Operations' },
  { path: '/admin/ingestion/tasks', label: 'Ingestion' },
  { path: '/admin/reviews', label: 'Review Queue' },
  { path: '/admin/publication', label: 'Publishing' },
  { path: '/admin/audit', label: 'Audit Log' }
];

function ShellPage({ title, description }: { title: string; description: string }) {
  return (
    <section className="panel">
      <p className="eyebrow">v1.0 route shell</p>
      <h1>{title}</h1>
      <p>{description}</p>
      <div className="status-grid">
        <div><ShieldCheck size={24} /> Published-only public data</div>
        <div><Database size={24} /> Evidence-backed facts</div>
        <div><Activity size={24} /> Health endpoint ready</div>
      </div>
    </section>
  );
}

function AdminPage() {
  return (
    <section className="panel admin-panel">
      <p className="eyebrow">admin v1.0 core workflow</p>
      <h1>Operations Command Center</h1>
      <p>Initial shell for ingestion, review, conflict handling, publication, source management, and audit workflows.</p>
      <ul>
        {adminRoutes.map((route) => (
          <li key={route.path}>
            <Link to={route.path}>{route.label}</Link>
          </li>
        ))}
      </ul>
    </section>
  );
}

export function App() {
  return (
    <main className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <Database size={28} />
          <span>World Cup 2026<br />Data Platform</span>
        </div>
        <nav>
          {publicRoutes.map((route) => (
            <Link key={route.path} to={route.path}>{route.label}</Link>
          ))}
          <Link to="/admin">Admin</Link>
        </nav>
      </aside>
      <section className="content">
        <header className="topbar">
          <div><CalendarDays size={18} /> v1.0 Development Readiness</div>
          <div><Users size={18} /> v1.1 comparison pages are reserved</div>
        </header>
        <Routes>
          {publicRoutes.map((route) => (
            <Route
              key={route.path}
              path={route.path}
              element={<ShellPage title={route.label} description={route.description} />}
            />
          ))}
          <Route path="/admin/*" element={<AdminPage />} />
        </Routes>
      </section>
    </main>
  );
}
