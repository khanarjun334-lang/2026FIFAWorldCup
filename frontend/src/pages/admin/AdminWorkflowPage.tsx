import { Activity, Eye, FileSearch, Filter, ListChecks, ShieldCheck } from 'lucide-react';
import { AdminDesignSurface } from '../../components/admin/AdminDesignSurface';
import { ReviewQueueWorkbench } from '../../components/admin/ReviewQueueWorkbench';
import { Button } from '../../components/ui/Button';
import { DataTable } from '../../components/ui/DataTable';
import { MetricCard } from '../../components/ui/MetricCard';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { type AdminPageConfig } from '../../data/platformContent';
import { AdminLayout } from '../../layouts/AdminLayout';

export function AdminWorkflowPage({ config }: { config: AdminPageConfig }) {
  if (config.title === 'Review Queue') {
    return (
      <AdminLayout>
        <ReviewQueueWorkbench config={config} />
      </AdminLayout>
    );
  }

  return (
    <AdminLayout>
      <section className="admin-page-header admin-command-header">
        <div>
          <p className="eyebrow">{config.eyebrow}</p>
          <h1>{config.title}</h1>
          <p>{config.description}</p>
          <p>Table-first workflow with filters, batch actions, and a detail panel reserved for API data.</p>
        </div>
        <div className="action-strip">
          <StatusBadge tone="warning">API integration pending</StatusBadge>
          <Button icon={ListChecks}>{config.primaryAction}</Button>
        </div>
      </section>
      <section className="admin-metric-grid admin-metric-strip">
        {config.metrics.map((metric) => (
          <MetricCard
            key={metric.label}
            icon={metric.tone === 'success' ? ShieldCheck : metric.tone === 'danger' ? Activity : FileSearch}
            label={metric.label}
            tone={metric.tone}
            trend={metric.trend}
            value={metric.value}
          />
        ))}
      </section>
      <AdminDesignSurface config={config} />
      <section className="admin-workflow-grid">
        <article className="admin-table-shell">
          <div className="table-header">
            <h2>{config.tableTitle}</h2>
            <div className="filter-row">
              <Button variant="secondary" icon={Filter}>Filters</Button>
              <Button variant="ghost">Reset</Button>
            </div>
          </div>
          <DataTable
            rows={config.rows}
            columns={[
              { key: 'item', header: 'Item' },
              { key: 'owner', header: 'Owner' },
              { key: 'status', header: 'Status', render: (row) => <StatusBadge tone={row.tone}>{row.status}</StatusBadge> }
            ]}
          />
        </article>
        <aside className="detail-panel admin-detail-card" aria-label={`${config.title} detail panel`}>
          <StatusBadge tone="info">{config.detailTitle}</StatusBadge>
          <strong className="detail-panel-heading">{config.detailTitle}</strong>
          <ul>
            {config.detailItems.map((item) => <li key={item}>{item}</li>)}
          </ul>
          <div className="detail-actions">
            <Button variant="secondary" icon={Eye}>Preview</Button>
            <Button variant="ghost">Open history</Button>
          </div>
        </aside>
      </section>
    </AdminLayout>
  );
}
