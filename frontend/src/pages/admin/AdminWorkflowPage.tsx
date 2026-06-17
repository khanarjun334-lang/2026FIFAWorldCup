import { Activity, Eye, FileSearch, Filter, ListChecks, ShieldCheck } from 'lucide-react';
import { useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { AdminDesignSurface } from '../../components/admin/AdminDesignSurface';
import { AdminPageExperience } from '../../components/admin/AdminPageExperience';
import { ReviewQueueWorkbench } from '../../components/admin/ReviewQueueWorkbench';
import { Button } from '../../components/ui/Button';
import { DataTable } from '../../components/ui/DataTable';
import { MetricCard } from '../../components/ui/MetricCard';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { type AdminPageConfig } from '../../data/platformContent';
import { AdminLayout } from '../../layouts/AdminLayout';
import { getMockAdminWorkspace } from '../../mocks/platformMockData';

export function AdminWorkflowPage({ config }: { config: AdminPageConfig }) {
  const [searchParams, setSearchParams] = useSearchParams();
  const [filtersOpen, setFiltersOpen] = useState(false);
  const mockWorkspace = useMemo(() => getMockAdminWorkspace(config), [config]);
  const workspaceRows = mockWorkspace.rows;
  const activeStatus = searchParams.get('status')?.toLocaleLowerCase() ?? '';
  const statusOptions = useMemo(
    () => Array.from(new Set(workspaceRows.map((row) => row.status.toLocaleLowerCase()))),
    [workspaceRows]
  );
  const filteredRows = useMemo(() => {
    if (!activeStatus) {
      return workspaceRows;
    }
    return workspaceRows.filter((row) => row.status.toLocaleLowerCase() === activeStatus);
  }, [activeStatus, workspaceRows]);

  function applyStatus(status: string) {
    const next = new URLSearchParams(searchParams);
    next.set('status', status);
    setSearchParams(next);
  }

  function resetFilters() {
    setSearchParams({});
    setFiltersOpen(false);
  }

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
          <StatusBadge tone="info">{mockWorkspace.sourceLabel}</StatusBadge>
          <StatusBadge tone="warning">API integration pending</StatusBadge>
          <span className="mock-refresh-chip">{mockWorkspace.updatedAt}</span>
          <Button icon={ListChecks}>{config.primaryAction}</Button>
        </div>
      </section>
      <section className="admin-metric-grid admin-metric-strip">
        {mockWorkspace.metrics.map((metric) => (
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
      <AdminPageExperience config={config} />
      <section className="admin-workflow-grid">
        <article className="admin-table-shell">
          <div className="table-header">
            <h2>{config.tableTitle}</h2>
            <div className="filter-row">
              {activeStatus && <StatusBadge tone="info">Status: {activeStatus}</StatusBadge>}
              <Button variant="secondary" icon={Filter} onClick={() => setFiltersOpen((value) => !value)}>Filters</Button>
              <Button variant="ghost" onClick={resetFilters}>Reset filters</Button>
            </div>
          </div>
          {filtersOpen && (
            <div className="admin-filter-panel" aria-label={`${config.title} filters`}>
              <span>Status</span>
              <div>
                {statusOptions.map((status) => (
                  <button
                    className={status === activeStatus ? 'active' : undefined}
                    key={status}
                    onClick={() => applyStatus(status)}
                    type="button"
                  >
                    {status}
                  </button>
                ))}
              </div>
            </div>
          )}
          <DataTable
            rows={filteredRows}
            emptyText="No records match current filters"
            getRowLabel={(row) => row.item}
            pageSize={5}
            selectable
            batchActions={[
              { label: 'Assign owner', onSelect: () => undefined },
              { label: 'Request review', onSelect: () => undefined, variant: 'ghost' }
            ]}
            columns={[
              { key: 'item', header: 'Item', sortable: true },
              { key: 'owner', header: 'Owner', sortable: true },
              { key: 'status', header: 'Status', sortable: true, render: (row) => <StatusBadge tone={row.tone}>{row.status}</StatusBadge> }
            ]}
          />
        </article>
        <aside className="detail-panel admin-detail-card" aria-label={`${config.title} detail panel`}>
          <StatusBadge tone="info">{config.detailTitle}</StatusBadge>
          <strong className="detail-panel-heading">{config.detailTitle}</strong>
          <ul>
            {mockWorkspace.detailItems.map((item) => <li key={item}>{item}</li>)}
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
