import { type LucideIcon } from 'lucide-react';

type MetricTone = 'success' | 'warning' | 'danger' | 'info' | 'neutral';

export function MetricCard({
  icon: Icon,
  label,
  tone = 'neutral',
  trend,
  value
}: {
  icon: LucideIcon;
  label: string;
  tone?: MetricTone;
  trend: string;
  value: string;
}) {
  return (
    <article className={`metric-card metric-card-${tone}`}>
      <div className="metric-icon">
        <Icon size={22} aria-hidden={true} />
      </div>
      <div>
        <p>{label}</p>
        <strong>{value}</strong>
        <span>{trend}</span>
      </div>
    </article>
  );
}
