import { Activity, BarChart3, Database, ShieldCheck } from 'lucide-react';
import { Link } from 'react-router-dom';
import heroImage from '../../assets/world-cup-hero.png';
import { InlineStat } from '../../components/public/InlineStat';
import { TeamMark } from '../../components/public/TeamMark';
import { SectionTitle } from '../../components/shared/SectionTitle';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { PublicLayout } from '../../layouts/PublicLayout';
import { mockPublicHomeSnapshot } from '../../mocks/platformMockData';

export function HomePage() {
  const heroMetricIcons = [Database, ShieldCheck, BarChart3];

  return (
    <PublicLayout mainClassName="public-home-main">
      <div
        className="public-immersive-home"
        data-testid="public-immersive-home"
        style={{ backgroundImage: `linear-gradient(90deg, rgba(3, 11, 22, 0.94) 0%, rgba(3, 11, 22, 0.68) 42%, rgba(3, 11, 22, 0.08) 100%), url(${heroImage})` }}
      >
        <section className="hero-section stadium-hero" data-testid="public-stadium-hero">
          <div className="hero-copy">
            <p className="eyebrow">The most trusted football intelligence platform</p>
            <h1>World Cup 2026 Data Center</h1>
            <div className="mock-source-row">
              <StatusBadge tone="info">{mockPublicHomeSnapshot.sourceLabel}</StatusBadge>
              <span>{mockPublicHomeSnapshot.freshness}</span>
            </div>
            <div className="hero-stats-strip">
              {mockPublicHomeSnapshot.heroMetrics.map((metric, index) => (
                <InlineStat
                  icon={heroMetricIcons[index] ?? Database}
                  key={metric.label}
                  label={metric.label}
                  value={metric.value}
                />
              ))}
            </div>
            <div className="hero-actions">
              <Link className="button button-primary hero-cta" to="/competitions/1">Explore tournament</Link>
              <Link className="button button-ghost hero-link" to="/matches">View all matches</Link>
            </div>
          </div>
          <aside className="tournament-card">
            <p>Tournament dates</p>
            <strong>Jun 11 - Jul 19, 2026</strong>
            <div>
              <span><b>16</b> Host cities</span>
              <span><b>104</b> Matches</span>
              <span><b>48</b> Teams</span>
            </div>
            <Link to="/competitions/1">View tournament guide</Link>
          </aside>
        </section>
      </div>

      <section className="home-dashboard-grid">
        <article className="glass-panel featured-matches">
          <SectionTitle title="Featured Matches" action="View all matches" />
          <div className="featured-match-grid">
            {mockPublicHomeSnapshot.featuredMatches.map((match) => (
              <Link className="featured-match-card" to={`/matches/${match.id}`} key={match.id}>
                <TeamMark name={match.home} />
                <div>
                  <small>{match.group}</small>
                  <span className="match-title">{match.label}</span>
                  <strong>{match.time}</strong>
                  <span>{match.venue}</span>
                  <StatusBadge tone={match.tone}>{match.status}</StatusBadge>
                </div>
                <TeamMark name={match.away} />
              </Link>
            ))}
          </div>
        </article>

        <article className="glass-panel data-integrity-card">
          <SectionTitle title="Data Integrity" />
          <div className="integrity-emblem">
            <ShieldCheck size={58} aria-hidden="true" />
            <strong>Verified Data</strong>
            <span>100% of statistics verified by official and trusted sources</span>
          </div>
        </article>

        <article className="glass-panel top-teams-panel">
          <SectionTitle title="Top Teams" action="View all teams" actionTo="/teams/10" />
          <div className="team-rank-strip">
            {mockPublicHomeSnapshot.topTeams.map((team, index) => (
              <div className="team-rank" key={team.name}>
                <TeamMark name={team.name} />
                <b>{index + 1}</b>
                <span>{team.name}</span>
                <small>{team.points}</small>
              </div>
            ))}
          </div>
        </article>

        <article className="glass-panel star-players-panel">
          <SectionTitle title="Star Players" action="View all players" actionTo="/players/100" />
          <div className="player-card-grid">
            {mockPublicHomeSnapshot.starPlayers.map((player, index) => (
              <Link className="star-player-card" to="/players/100" key={player.name}>
                <div className={`player-portrait player-portrait-${index}`} />
                <strong>{player.name}</strong>
                <span>{player.role}</span>
                <b>{player.rating}</b>
                <small>Form {player.form}</small>
              </Link>
            ))}
          </div>
        </article>

        <article className="glass-panel insights-panel">
          <SectionTitle title="Tournament Insights" action="View insights" actionTo="/insights/bench-impact" />
          {mockPublicHomeSnapshot.insights.map((item, index) => (
            <div className="insight-row" key={item.label}>
              <Activity size={16} aria-hidden="true" />
              <span>{item.label}</span>
              <StatusBadge tone={item.tone}>{index === 0 ? 'Trending' : 'Analysis'}</StatusBadge>
            </div>
          ))}
        </article>
      </section>
    </PublicLayout>
  );
}
