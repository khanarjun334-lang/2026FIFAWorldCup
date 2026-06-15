import { CalendarDays, Database, ShieldCheck } from 'lucide-react';
import heroImage from '../../assets/world-cup-hero.png';
import { PublicPageSurface } from '../../components/public/PublicPageSurfaces';
import { MetricCard } from '../../components/ui/MetricCard';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { type PublicPageConfig } from '../../data/platformContent';
import { PublicLayout } from '../../layouts/PublicLayout';

export function PublicDataPage({ config }: { config: PublicPageConfig }) {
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
      <PublicPageSurface config={config} />
    </PublicLayout>
  );
}
