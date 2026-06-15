import { Link } from 'react-router-dom';
import { StatusBadge } from '../ui/StatusBadge';

export function MatchCard({
  away,
  home,
  status,
  time
}: {
  away: string;
  home: string;
  status: string;
  time: string;
}) {
  return (
    <Link className="match-card" to="/matches/1000">
      <span>{time}</span>
      <strong>{home} vs {away}</strong>
      <StatusBadge tone={status === 'Published' ? 'success' : 'warning'}>{status}</StatusBadge>
    </Link>
  );
}
