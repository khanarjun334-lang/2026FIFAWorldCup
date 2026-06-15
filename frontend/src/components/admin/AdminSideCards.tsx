import { AlertTriangle } from 'lucide-react';
import { SectionTitle } from '../shared/SectionTitle';
import { StatusBadge } from '../ui/StatusBadge';

export function IngestionHealthCard() {
  return (
    <article className="admin-side-card">
      <SectionTitle title="Ingestion Health" action="View details" actionTo="/admin/ingestion/tasks" />
      <div className="admin-ring">98.7%<small>Success Rate</small></div>
      <p>Total events <strong>13,011</strong> Avg. latency <strong>148ms</strong></p>
    </article>
  );
}

export function ConflictAlertsCard() {
  return (
    <article className="admin-side-card">
      <SectionTitle title="Conflict Alerts" action="View all" actionTo="/admin/conflicts" />
      {['Player market value mismatch', 'Match event timestamp conflict', 'Team lineup player mismatch'].map((item, index) => (
        <div className="admin-alert-row" key={item}>
          <AlertTriangle size={16} aria-hidden="true" />
          <span>{item}</span>
          <StatusBadge tone={index === 0 ? 'danger' : 'warning'}>{index === 0 ? 'High' : 'Medium'}</StatusBadge>
        </div>
      ))}
    </article>
  );
}

export function TopSourcesCard() {
  return (
    <article className="admin-side-card">
      <SectionTitle title="Top Sources" action="View all" actionTo="/admin/sources" />
      {['FIFA Official', 'Transfermarkt', 'ESPN', 'Sports Daily'].map((source, index) => (
        <div className="source-row" key={source}>
          <span>{source}</span>
          <b>{5842 - index * 921}</b>
          <small>{(99.2 - index * 1.2).toFixed(1)}%</small>
        </div>
      ))}
    </article>
  );
}
