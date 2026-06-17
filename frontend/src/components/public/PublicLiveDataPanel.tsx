import { Link, useParams, useSearchParams } from 'react-router-dom';
import { createPublicApi, type PageResult, type PublicMatch, type PublicTeamBundle } from '../../api/public';
import { type PublicVisualKind } from '../../data/platformContent';
import { useApiResource } from '../../hooks/useApiResource';
import {
  mockPublicApi,
  type MockBenchImpact,
  type MockCompetitionSummary,
  type MockPlayerProfile,
  type MockTeamComparison
} from '../../mocks/platformMockData';
import { Button } from '../ui/Button';
import { ErrorState, Skeleton } from '../ui/Feedback';
import { StatusBadge } from '../ui/StatusBadge';

type PublicApi = Partial<ReturnType<typeof createPublicApi>> & Partial<typeof mockPublicApi>;

type LiveData =
  | { kind: 'team'; value: PublicTeamBundle }
  | { kind: 'schedule'; value: PageResult<PublicMatch> }
  | { kind: 'match'; value: PublicMatch }
  | { kind: 'comparison'; value: MockTeamComparison }
  | { kind: 'bench'; value: MockBenchImpact }
  | { kind: 'competition'; value: MockCompetitionSummary }
  | { kind: 'player'; value: MockPlayerProfile }
  | { kind: 'unsupported' };

function toNumber(value: string | undefined) {
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : undefined;
}

function createLoader({
  api,
  competitionId,
  matchId,
  playerId,
  teamA,
  teamB,
  teamId,
  visual
}: {
  api: PublicApi;
  competitionId?: number;
  matchId?: number;
  playerId?: number;
  teamA?: number;
  teamB?: number;
  teamId?: number;
  visual: PublicVisualKind;
}) {
  return async (): Promise<LiveData> => {
    if (visual === 'team' && teamId && api.getTeamBundle) {
      return { kind: 'team', value: await api.getTeamBundle(teamId) };
    }
    if (visual === 'schedule' && api.listMatches) {
      return { kind: 'schedule', value: await api.listMatches({ page: 1, pageSize: 5 }) };
    }
    if (visual === 'match' && matchId && api.getMatch) {
      return { kind: 'match', value: await api.getMatch(matchId) };
    }
    if (visual === 'comparison' && api.getTeamComparison) {
      return { kind: 'comparison', value: await api.getTeamComparison(teamA, teamB) };
    }
    if (visual === 'bench' && api.getBenchImpact) {
      return { kind: 'bench', value: await api.getBenchImpact() };
    }
    if (visual === 'competition' && api.getCompetitionSummary) {
      return { kind: 'competition', value: await api.getCompetitionSummary(competitionId) };
    }
    if (visual === 'player' && api.getPlayerProfile) {
      return { kind: 'player', value: await api.getPlayerProfile(playerId) };
    }
    return { kind: 'unsupported' };
  };
}

export function PublicLiveDataPanel({
  api = mockPublicApi,
  visual
}: {
  api?: PublicApi;
  visual: PublicVisualKind;
}) {
  const params = useParams();
  const [searchParams] = useSearchParams();
  const competitionId = toNumber(params.competitionId);
  const teamId = toNumber(params.teamId);
  const playerId = toNumber(params.playerId);
  const matchId = toNumber(params.matchId);
  const teamA = toNumber(searchParams.get('teamA') ?? undefined) ?? 10;
  const teamB = toNumber(searchParams.get('teamB') ?? undefined) ?? 11;
  const { data, error, isLoading, reload } = useApiResource(
    createLoader({ api, competitionId, matchId, playerId, teamA, teamB, teamId, visual }),
    [api, competitionId, matchId, playerId, teamA, teamB, teamId, visual]
  );

  if (data?.kind === 'unsupported') {
    return null;
  }

  return (
    <section className="public-live-panel" aria-label="Live public data">
      <div className="public-live-header">
        <div>
          <p className="eyebrow">Published API</p>
          <h2>Live published data</h2>
        </div>
        <StatusBadge tone={error ? 'warning' : 'success'}>{error ? 'Fallback' : 'Mock API response'}</StatusBadge>
      </div>

      {isLoading && <Skeleton label="Loading live public data" />}

      {error && (
        <ErrorState
          title="Live data unavailable"
          description="Static design preview remains available below."
          action={<Button variant="secondary" onClick={reload}>Retry live data</Button>}
        />
      )}

      {!isLoading && !error && data?.kind === 'team' && (
        <div className="public-live-grid">
          <article>
            <span>Team</span>
            <strong>{data.value.team.name}</strong>
            <small>{data.value.team.country} · {data.value.team.publishStatus}</small>
          </article>
          <article>
            <span>Tactical setup</span>
            <strong>Formation {data.value.squad.formation || data.value.team.formation}</strong>
            <small>{data.value.squad.starters.length} starters</small>
          </article>
          <article>
            <span>Schedule</span>
            <strong>{data.value.schedule.total} matches</strong>
            <small>Published team schedule</small>
          </article>
        </div>
      )}

      {!isLoading && !error && data?.kind === 'schedule' && (
        <div className="public-live-list">
          <strong>{data.value.total} published matches</strong>
          {data.value.list.slice(0, 5).map((match) => (
            <Link
              aria-label={`${match.homeTeamName} vs ${match.awayTeamName} ${match.stageName}`}
              key={match.id}
              to={`/matches/${match.id}`}
            >
              <span>{match.homeTeamName} vs {match.awayTeamName}</span>
              <small>{match.stageName} · {match.venue || 'Venue pending'}</small>
            </Link>
          ))}
        </div>
      )}

      {!isLoading && !error && data?.kind === 'match' && (
        <div className="public-live-grid public-live-grid-match">
          <article>
            <span>Fixture</span>
            <strong>{data.value.homeTeamName} vs {data.value.awayTeamName}</strong>
            <small>{data.value.stageName}</small>
          </article>
          <article>
            <span>Venue</span>
            <strong>{data.value.venue || 'Venue pending'}</strong>
            <small>{data.value.matchTime}</small>
          </article>
          <article>
            <span>Status</span>
            <strong>{data.value.status}</strong>
            <small>{data.value.score || 'Score pending'}</small>
          </article>
        </div>
      )}

      {!isLoading && !error && data?.kind === 'comparison' && (
        <div className="public-live-comparison">
          <StatusBadge tone="info">{data.value.sourceLabel}</StatusBadge>
          <div className="public-live-versus">
            <strong>{data.value.leftTeam}</strong>
            <span>{data.value.winnerDelta}</span>
            <strong>{data.value.rightTeam}</strong>
          </div>
          <p>{data.value.insight}</p>
          <div className="public-live-metric-list">
            {data.value.metrics.map((metric) => (
              <article key={metric.label}>
                <b>{metric.left}</b>
                <span>{metric.label}<small>{metric.edge}</small></span>
                <b>{metric.right}</b>
              </article>
            ))}
          </div>
        </div>
      )}

      {!isLoading && !error && data?.kind === 'bench' && (
        <div className="public-live-bench">
          <StatusBadge tone="info">{data.value.sourceLabel}</StatusBadge>
          <p>{data.value.summary}</p>
          <div className="public-live-list">
            {data.value.players.map((player) => (
              <Link aria-label={`${player.name} ${player.role}`} key={player.id} to={`/players/${player.id}`}>
                <span>{player.name}</span>
                <small>{player.role} - {player.score}</small>
              </Link>
            ))}
          </div>
        </div>
      )}

      {!isLoading && !error && data?.kind === 'competition' && (
        <div className="public-live-grid public-live-grid-competition">
          <article>
            <span>{data.value.sourceLabel}</span>
            <strong>{data.value.title}</strong>
            <small>{data.value.timeline[0]}</small>
          </article>
          {data.value.stats.map((stat) => (
            <article key={stat.label}>
              <span>Competition metric</span>
              <strong>{stat.value} {stat.label}</strong>
              <small>Published snapshot</small>
            </article>
          ))}
        </div>
      )}

      {!isLoading && !error && data?.kind === 'player' && (
        <div className="public-live-player">
          <StatusBadge tone="info">{data.value.sourceLabel}</StatusBadge>
          <div className="public-live-player-card">
            <div>
              <span>{data.value.team}</span>
              <strong>{data.value.name}</strong>
              <small>{data.value.role}</small>
            </div>
            <b>{data.value.rating}</b>
          </div>
          <p>Evidence score {data.value.evidenceScore}</p>
          <div className="public-live-metric-list">
            {data.value.attributes.map((attribute) => (
              <article key={attribute.label}>
                <b>{attribute.value}</b>
                <span>{attribute.label}<small>mock profile metric</small></span>
                <b>{attribute.value >= 94 ? 'Elite' : 'High'}</b>
              </article>
            ))}
          </div>
        </div>
      )}
    </section>
  );
}
