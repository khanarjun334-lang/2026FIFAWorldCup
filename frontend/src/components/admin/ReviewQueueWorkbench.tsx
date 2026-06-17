import { AlertTriangle, CheckCircle2, ChevronDown, Filter, ShieldCheck, XCircle } from 'lucide-react';
import { type AdminPageConfig } from '../../data/platformContent';
import { getMockReviewQueueSnapshot } from '../../mocks/platformMockData';
import { Button } from '../ui/Button';
import { StatusBadge } from '../ui/StatusBadge';

export function ReviewQueueWorkbench({ config }: { config: AdminPageConfig }) {
  const reviewSnapshot = getMockReviewQueueSnapshot(config);

  return (
    <>
      <section className="review-queue-header">
        <div>
          <h2>REVIEW QUEUE</h2>
          <h1>Review Queue</h1>
          <p>{config.description}</p>
          <p>Table-first workflow with filters, batch actions, and a detail panel reserved for API data.</p>
        </div>
        <div className="action-strip">
          <StatusBadge tone="info">{reviewSnapshot.sourceLabel}</StatusBadge>
          <StatusBadge tone="warning">API integration pending</StatusBadge>
          <span className="mock-refresh-chip">{reviewSnapshot.updatedAt}</span>
        </div>
      </section>
      <section className="review-workbench" data-testid="admin-review-queue-surface">
        <div className="review-list-pane">
          <div className="review-filter-bar">
            <Button variant="secondary" icon={Filter}>Filters</Button>
            {['All Entity Types', 'All Sources', 'All Priorities', 'All Assignees', 'More Filters'].map((filter) => (
              <button className="filter-pill" type="button" key={filter}>{filter}<ChevronDown size={14} aria-hidden="true" /></button>
            ))}
            <Button variant="ghost">Save View</Button>
          </div>
          <div className="review-tabs">
            {['All 24', 'High Priority 6', 'Conflicts 7', 'My Tasks 9', 'Unassigned 12'].map((tab, index) => (
              <button className={index === 0 ? 'active' : undefined} type="button" key={tab}>{tab}</button>
            ))}
          </div>
          <div className="review-table">
            <div className="review-row review-head">
              <span>Fact Summary</span>
              <span>Entity Type</span>
              <span>Sources</span>
              <span>Conflict Status</span>
              <span>Priority</span>
              <span>Assignee</span>
              <span>Age</span>
            </div>
            {reviewSnapshot.rows.map((row, index) => (
              <div className={index === 0 ? 'review-row selected' : 'review-row'} key={row.id}>
                <span><i className={`dot dot-${row.tone}`} />{row.item}<small>From EUR160.0M to EUR180.0M</small></span>
                <span>{index % 2 === 0 ? 'Player' : 'Team'}<small>{index % 2 === 0 ? 'Market Value' : 'Squad'}</small></span>
                <span><ShieldCheck size={14} aria-hidden="true" /> FIFA Official</span>
                <span><StatusBadge tone={row.tone}>{row.tone === 'danger' ? 'Major Conflict' : 'No Conflicts'}</StatusBadge></span>
                <span><StatusBadge tone={row.tone}>{row.status}</StatusBadge></span>
                <span>{row.owner}</span>
                <span>{index === 0 ? '18m' : `${index + 1}h`}</span>
              </div>
            ))}
          </div>
        </div>
        <aside className="review-detail-panel">
          <button className="panel-close" type="button" aria-label="Close detail"><XCircle size={18} aria-hidden="true" /></button>
          <h2>{reviewSnapshot.detailTitle}</h2>
          <p className="reviewer-confidence">{reviewSnapshot.confidenceLabel}</p>
          <div className="detail-meta-grid">
            {reviewSnapshot.detailMeta.map((meta) => (
              <span key={meta.label}><b>{meta.label}</b>{meta.value}</span>
            ))}
          </div>
          <section className="evidence-summary-card">
            <h3>Evidence Summary</h3>
            <div className="confidence-ring">92%<small>Very High</small></div>
            <ul>
              {reviewSnapshot.evidenceItems.map((evidence) => {
                const Icon = evidence.tone === 'warning' || evidence.tone === 'danger' ? AlertTriangle : ShieldCheck;
                return (
                  <li key={evidence.source}>
                    <Icon size={16} aria-hidden="true" /> {evidence.source} <b>{evidence.score}</b>
                  </li>
                );
              })}
            </ul>
          </section>
          <section className="conflict-check-card">
            <h3>Conflict Check</h3>
            <div className="conflict-columns">
              {reviewSnapshot.conflictItems.map((item) => (
                <span className={item.status} key={item.label}>{item.label} <b>{item.value}</b></span>
              ))}
            </div>
            <p>Different values reported: EUR180.0M vs EUR160.0M.</p>
          </section>
          <div className="review-actions">
            <Button variant="success" icon={CheckCircle2}>Approve Fact</Button>
            <Button variant="secondary" icon={AlertTriangle}>Request Evidence</Button>
            <Button variant="danger" icon={XCircle}>Reject Fact</Button>
          </div>
        </aside>
      </section>
    </>
  );
}
