import { AlertTriangle, CloudUpload, Database, FileSearch, ListChecks, ShieldCheck } from 'lucide-react';
import { Link } from 'react-router-dom';
import { ConflictAlertsCard, IngestionHealthCard, TopSourcesCard } from '../../components/admin/AdminSideCards';
import { Button } from '../../components/ui/Button';
import { DataTable } from '../../components/ui/DataTable';
import { MetricCard } from '../../components/ui/MetricCard';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { AdminLayout } from '../../layouts/AdminLayout';
import { mockAdminDashboardSnapshot } from '../../mocks/platformMockData';

const dashboardMetricIcons = [Database, ShieldCheck, AlertTriangle, FileSearch, CloudUpload];

export function AdminOverviewPage() {
  const dashboard = mockAdminDashboardSnapshot;

  return (
    <AdminLayout>
      <section className="admin-page-header admin-command-header">
        <div>
          <p className="eyebrow">Operations</p>
          <h1>Operations Command Center</h1>
          <p>Monitor data quality, review pressure, publication readiness, and source health.</p>
        </div>
        <div className="action-strip">
          <StatusBadge tone="info">{dashboard.sourceLabel}</StatusBadge>
          <StatusBadge tone="warning">API integration pending</StatusBadge>
          <span className="mock-refresh-chip">{dashboard.updatedAt}</span>
          <Button icon={ListChecks}>Open review queue</Button>
        </div>
      </section>
      <section className="admin-metric-grid admin-metric-strip">
        {dashboard.metrics.map((metric, index) => (
          <MetricCard
            key={metric.label}
            icon={dashboardMetricIcons[index] ?? Database}
            label={metric.label}
            tone={metric.tone}
            trend={metric.trend}
            value={metric.value}
          />
        ))}
      </section>
      <section className="admin-dashboard-grid">
        <article className="admin-table-shell ops-review-preview">
          <div className="table-header">
            <h2>Review Queue</h2>
            <Link className="button button-secondary" to="/admin/reviews">View all</Link>
          </div>
          <DataTable
            rows={dashboard.reviewRows}
            columns={[
              { key: 'item', header: 'Fact Summary' },
              { key: 'owner', header: 'Assignee' },
              { key: 'status', header: 'Priority', render: (row) => <StatusBadge tone={row.tone}>{row.status}</StatusBadge> }
            ]}
          />
        </article>
        <article className="ops-side-stack">
          <IngestionHealthCard data={dashboard.ingestionHealth} />
          <ConflictAlertsCard alerts={dashboard.conflictAlerts} />
          <TopSourcesCard sources={dashboard.topSources} />
        </article>
      </section>
    </AdminLayout>
  );
}
