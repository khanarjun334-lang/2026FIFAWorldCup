import { AlertTriangle } from 'lucide-react';
import { type StatusTone } from '../../data/platformContent';
import { SectionTitle } from '../shared/SectionTitle';
import { StatusBadge } from '../ui/StatusBadge';

type IngestionHealthData = {
  avgLatency: string;
  label: string;
  sla: string;
  successRate: string;
  totalEvents: string;
};

type ConflictAlertData = {
  item: string;
  status: string;
  tone: StatusTone;
};

type TopSourceData = {
  facts: string;
  name: string;
  trust: string;
};

const defaultIngestionHealth: IngestionHealthData = {
  avgLatency: '148ms',
  label: 'Success Rate',
  sla: 'Freshness SLA 97%',
  successRate: '98.7%',
  totalEvents: '13,011'
};

const defaultConflictAlerts: ConflictAlertData[] = [
  { item: 'Player market value mismatch', status: 'High', tone: 'danger' },
  { item: 'Match event timestamp conflict', status: 'Medium', tone: 'warning' },
  { item: 'Team lineup player mismatch', status: 'Medium', tone: 'warning' }
];

const defaultTopSources: TopSourceData[] = [
  { facts: '5,842', name: 'FIFA Official', trust: '99.2%' },
  { facts: '4,921', name: 'Transfermarkt', trust: '98.0%' },
  { facts: '4,000', name: 'ESPN', trust: '96.8%' },
  { facts: '3,079', name: 'Sports Daily', trust: '95.6%' }
];

export function IngestionHealthCard({ data = defaultIngestionHealth }: { data?: IngestionHealthData }) {
  return (
    <article className="admin-side-card">
      <SectionTitle title="Ingestion Health" action="View details" actionTo="/admin/ingestion/tasks" />
      <div className="admin-ring">{data.successRate}<small>{data.label}</small></div>
      <p>Total events <strong>{data.totalEvents}</strong> Avg. latency <strong>{data.avgLatency}</strong></p>
      <p className="admin-side-kicker">{data.sla}</p>
    </article>
  );
}

export function ConflictAlertsCard({ alerts = defaultConflictAlerts }: { alerts?: ConflictAlertData[] }) {
  return (
    <article className="admin-side-card">
      <SectionTitle title="Conflict Alerts" action="View all" actionTo="/admin/conflicts" />
      {alerts.map((alert) => (
        <div className="admin-alert-row" key={alert.item}>
          <AlertTriangle size={16} aria-hidden="true" />
          <span>{alert.item}</span>
          <StatusBadge tone={alert.tone}>{alert.status}</StatusBadge>
        </div>
      ))}
    </article>
  );
}

export function TopSourcesCard({ sources = defaultTopSources }: { sources?: TopSourceData[] }) {
  return (
    <article className="admin-side-card">
      <SectionTitle title="Top Sources" action="View all" actionTo="/admin/sources" />
      {sources.map((source) => (
        <div className="source-row" key={source.name}>
          <span>{source.name}</span>
          <b>{source.facts}</b>
          <small>{source.trust}</small>
        </div>
      ))}
    </article>
  );
}
