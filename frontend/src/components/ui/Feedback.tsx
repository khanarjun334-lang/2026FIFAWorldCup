import { type ReactNode } from 'react';
import { AlertTriangle, FileSearch, Loader2 } from 'lucide-react';

export function EmptyState({ title, description, action }: { title: string; description: string; action?: ReactNode }) {
  return (
    <div className="empty-state">
      <FileSearch size={28} aria-hidden="true" />
      <h3>{title}</h3>
      <p>{description}</p>
      {action}
    </div>
  );
}
export function ErrorState({
  code,
  description,
  title,
  traceId
}: {
  code?: string;
  description: string;
  title: string;
  traceId?: string;
}) {
  return (
    <div className="error-state" role="alert">
      <AlertTriangle size={28} aria-hidden="true" />
      <h3>{title}</h3>
      <p>{description}</p>
      {(code || traceId) && <small>{[code, traceId].filter(Boolean).join(' · ')}</small>}
    </div>
  );
}

export function Skeleton({ label = 'Loading content' }: { label?: string }) {
  return (
    <div className="skeleton" role="status" aria-label={label}>
      <Loader2 size={18} aria-hidden="true" />
      <span>{label}</span>
    </div>
  );
}
