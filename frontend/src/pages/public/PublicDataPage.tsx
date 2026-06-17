import { CalendarDays, Database, ShieldCheck } from 'lucide-react';
import { useSearchParams } from 'react-router-dom';
import heroImage from '../../assets/world-cup-hero.png';
import { PublicLiveDataPanel } from '../../components/public/PublicLiveDataPanel';
import { PublicPageSurface } from '../../components/public/PublicPageSurfaces';
import { EmptyState, ErrorState, Skeleton } from '../../components/ui/Feedback';
import { MetricCard } from '../../components/ui/MetricCard';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { type PublicPageConfig } from '../../data/platformContent';
import { PublicLayout } from '../../layouts/PublicLayout';

export function PublicDataPage({ config }: { config: PublicPageConfig }) {
  const [searchParams] = useSearchParams();
  const state = searchParams.get('state');

  if (state === 'loading') {
    return (
      <PublicLayout>
        <section className="public-page-state">
          <Skeleton label="Loading public page data" />
        </section>
      </PublicLayout>
    );
  }

  if (state === 'empty') {
    return (
      <PublicLayout>
        <section className="public-page-state">
          <EmptyState
            title="No published data yet"
            description="This page is waiting for the first published snapshot from the data platform."
          />
        </section>
      </PublicLayout>
    );
  }

  if (state === 'error') {
    return (
      <PublicLayout>
        <section className="public-page-state">
          <ErrorState
            code="PUBLIC_PAGE_LOAD_FAILED"
            title="Unable to load public data"
            description="The published snapshot could not be loaded. Retry after the API is available."
          />
        </section>
      </PublicLayout>
    );
  }

  return (
    <PublicLayout>
      <section
        className="public-page-hero concept-detail-hero"
        style={{ backgroundImage: `linear-gradient(90deg, rgba(3, 11, 22, 0.94), rgba(3, 11, 22, 0.62)), url(${heroImage})` }}
      >
        <div>
          <p className="eyebrow">{config.eyebrow}</p>
          <h1>{config.title}</h1>
          <p>{config.summary}</p>
          <div className="detail-verification-row">
            <StatusBadge tone="success">Verified</StatusBadge>
            <span>Football Data Trust</span>
          </div>
        </div>
        <div className="public-page-metrics">
          {config.metrics.map((metric) => (
            <MetricCard
              key={metric.label}
              icon={metric.tone === 'success' ? ShieldCheck : metric.tone === 'warning' ? CalendarDays : Database}
              label={metric.label}
              tone={metric.tone}
              trend={metric.trend}
              value={metric.value}
            />
          ))}
        </div>
      </section>
      <PublicLiveDataPanel visual={config.visual} />
      <PublicPageSurface config={config} />
    </PublicLayout>
  );
}
