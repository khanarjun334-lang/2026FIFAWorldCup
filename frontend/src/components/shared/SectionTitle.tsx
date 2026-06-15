import { Link } from 'react-router-dom';

export function SectionTitle({
  action,
  actionTo = '/matches',
  title
}: {
  action?: string;
  actionTo?: string;
  title: string;
}) {
  return (
    <div className="section-title">
      <h2>{title}</h2>
      {action && <Link to={actionTo}>{action}</Link>}
    </div>
  );
}
