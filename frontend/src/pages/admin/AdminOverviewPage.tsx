import { AlertTriangle, CloudUpload, Database, FileSearch, ListChecks, ShieldCheck } from 'lucide-react';
import { Link } from 'react-router-dom';
import { ConflictAlertsCard, IngestionHealthCard, TopSourcesCard } from '../../components/admin/AdminSideCards';
import { Button } from '../../components/ui/Button';
import { DataTable } from '../../components/ui/DataTable';
import { MetricCard } from '../../components/ui/MetricCard';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { adminPageConfigs } from '../../data/platformContent';
import { AdminLayout } from '../../layouts/AdminLayout';

export function AdminOverviewPage() {
  return (
    <AdminLayout>
      <section className="admin-page-header admin-command-header">
        <div>
          <p className="eyebrow">Operations</p>
          <h1>Operations Command Center</h1>
          <p>Monitor data quality, review pressure, publication readiness, and source health.</p>
        </div>
        <Button icon={ListChecks}>Open review queue</Button>
      </section>
      <section className="admin-metric-grid admin-metric-strip">
        <MetricCard label="Facts Processed" value="486,214" trend="+18.2% vs last 7 days" icon={Database} tone="info" />
        <MetricCard label="Verified Facts" value="98.6%" trend="+2.1pp vs last 7 days" icon={ShieldCheck} tone="success" />
        <MetricCard label="Conflicts Detected" value="237" trend="+12.7% vs last 7 days" icon={AlertTriangle} tone="warning" />
        <MetricCard label="Pending Review" value="24" trend="+8 vs last 7 days" icon={FileSearch} tone="danger" />
        <MetricCard label="Published Today" value="1,562" trend="+24.5% vs yesterday" icon={CloudUpload} tone="info" />
      </section>
      <section className="admin-dashboard-grid">
        <article className="admin-table-shell ops-review-preview">
          <div className="table-header">
            <h2>Review Queue</h2>
            <Link className="button button-secondary" to="/admin/reviews">View all</Link>
          </div>
          <DataTable
            rows={adminPageConfigs.reviews.rows.slice(0, 5)}
            columns={[
              { key: 'item', header: 'Fact Summary' },
              { key: 'owner', header: 'Assignee' },
              { key: 'status', header: 'Priority', render: (row) => <StatusBadge tone={row.tone}>{row.status}</StatusBadge> }
            ]}
          />
        </article>
        <article className="ops-side-stack">
          <IngestionHealthCard />
          <ConflictAlertsCard />
          <TopSourcesCard />
        </article>
      </section>
    </AdminLayout>
  );
}
