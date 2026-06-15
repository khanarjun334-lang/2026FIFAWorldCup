import { Activity, BarChart3, Database, ShieldCheck } from 'lucide-react';
import { Link } from 'react-router-dom';
import heroImage from '../../assets/world-cup-hero.png';
import { InlineStat } from '../../components/public/InlineStat';
import { TeamMark } from '../../components/public/TeamMark';
import { SectionTitle } from '../../components/shared/SectionTitle';
import { StatusBadge } from '../../components/ui/StatusBadge';
import { featuredMatches, starPlayers, topTeams } from '../../data/platformContent';
import { PublicLayout } from '../../layouts/PublicLayout';

export function HomePage() {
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
            <div className="hero-stats-strip">
              <InlineStat icon={Database} value="24,832" label="Data points / match" />
              <InlineStat icon={ShieldCheck} value="100%" label="Verified sources" />
              <InlineStat icon={BarChart3} value="186" label="Teams analyzed" />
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
            {featuredMatches.map(([home, away, time, venue, group]) => (
              <Link className="featured-match-card" to="/matches/1000" key={`${home}-${away}`}>
                <TeamMark name={home} />
                <div>
                  <small>{group} - Matchday 2</small>
                  <strong>{time}</strong>
                  <span>{venue}</span>
                  <StatusBadge tone="warning">Upcoming</StatusBadge>
                </div>
                <TeamMark name={away} />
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
            {topTeams.map((team, index) => (
              <div className="team-rank" key={team}>
                <TeamMark name={team} />
                <b>{index + 1}</b>
                <span>{team}</span>
                <small>{1842 - index * 29}</small>
              </div>
            ))}
          </div>
        </article>

        <article className="glass-panel star-players-panel">
          <SectionTitle title="Star Players" action="View all players" actionTo="/players/100" />
          <div className="player-card-grid">
            {starPlayers.map(([name, role, rating, form], index) => (
              <Link className="star-player-card" to="/players/100" key={name}>
                <div className={`player-portrait player-portrait-${index}`} />
                <strong>{name}</strong>
                <span>{role}</span>
                <b>{rating}</b>
                <small>Form {form}</small>
              </Link>
            ))}
          </div>
        </article>

        <article className="glass-panel insights-panel">
          <SectionTitle title="Tournament Insights" action="View insights" actionTo="/players/100" />
          {['Power Rankings Update', 'Injury Report - Key Players', 'Tactical Trends to Watch'].map((item, index) => (
            <div className="insight-row" key={item}>
              <Activity size={16} aria-hidden="true" />
              <span>{item}</span>
              <StatusBadge tone={index === 0 ? 'warning' : 'success'}>{index === 0 ? 'Trending' : 'Analysis'}</StatusBadge>
            </div>
          ))}
        </article>
      </section>
    </PublicLayout>
  );
}
