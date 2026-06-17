import { CalendarDays, CheckCircle2, ClipboardList, MapPin, ShieldCheck, Trophy } from 'lucide-react';
import { type ReactNode } from 'react';
import { type PublicModule, type PublicPageConfig } from '../../data/platformContent';
import { StatusBadge } from '../ui/StatusBadge';
import { MatchCard } from './MatchCard';
import { PublicVisualPanel } from './PublicVisualPanel';
import { TeamMark } from './TeamMark';

function ModuleCards({ modules }: { modules: PublicModule[] }) {
  return (
    <div className="module-grid" aria-label="Page modules">
      {modules.map((module) => (
        <article className="module-card" key={module.title}>
          <StatusBadge tone="info">{module.meta}</StatusBadge>
          <h2>{module.title}</h2>
          <p>{module.body}</p>
        </article>
      ))}
    </div>
  );
}

function SurfaceShell({
  children,
  config,
  testId
}: {
  children: ReactNode;
  config: PublicPageConfig;
  testId: string;
}) {
  return (
    <section className="public-design-surface" data-testid={testId}>
      <div className="public-surface-grid">
        <PublicVisualPanel kind={config.visual} />
        <ModuleCards modules={config.modules} />
      </div>
      <div className="public-surface-detail-grid">
        {children}
      </div>
    </section>
  );
}

function CompetitionSurface({ config }: { config: PublicPageConfig }) {
  return (
    <SurfaceShell config={config} testId="competition-detail-surface">
      <article className="design-card host-map-panel">
        <div className="card-heading-row">
          <MapPin size={18} aria-hidden="true" />
          <h2>Host cities map</h2>
        </div>
        <div className="host-city-grid">
          {['Vancouver', 'Seattle', 'Los Angeles', 'Mexico City', 'Miami', 'Toronto'].map((city, index) => (
            <span className={index === 3 ? 'active' : undefined} key={city}>{city}</span>
          ))}
        </div>
        <p>Grouped by country and timezone so match cards can surface venue context without leaving the competition hub.</p>
      </article>
      <article className="design-card evidence-stack-card">
        <div className="card-heading-row">
          <ShieldCheck size={18} aria-hidden="true" />
          <h2>Published evidence</h2>
        </div>
        {['Official fixture snapshot', 'Host venue confirmation', 'Standing rule approval'].map((item) => (
          <div className="evidence-row" key={item}>
            <CheckCircle2 size={16} aria-hidden="true" />
            <span>{item}</span>
            <StatusBadge tone="success">Trusted</StatusBadge>
          </div>
        ))}
      </article>
    </SurfaceShell>
  );
}

function TeamSurface({ config }: { config: PublicPageConfig }) {
  return (
    <SurfaceShell config={config} testId="team-detail-surface">
      <article className="design-card">
        <div className="card-heading-row">
          <Trophy size={18} aria-hidden="true" />
          <h2>Starting XI</h2>
        </div>
        <div className="lineup-strip">
          {['LW', 'ST', 'RW', 'CM', 'DM', 'CM', 'LB', 'CB', 'CB', 'RB', 'GK'].map((position, index) => (
            <span key={`${position}-${index}`}>{position}<b>{index === 1 ? '91' : index === 10 ? '86' : '84'}</b></span>
          ))}
        </div>
      </article>
      <article className="design-card">
        <div className="card-heading-row">
          <ClipboardList size={18} aria-hidden="true" />
          <h2>Performance radar</h2>
        </div>
        {[
          ['Pressing', 86],
          ['Possession', 73],
          ['Transition', 91],
          ['Set pieces', 78]
        ].map(([label, value]) => (
          <div className="surface-bar-row" key={label}>
            <span>{label}</span>
            <div><i style={{ width: `${value}%` }} /></div>
            <strong>{value}</strong>
          </div>
        ))}
      </article>
    </SurfaceShell>
  );
}

function PlayerSurface({ config }: { config: PublicPageConfig }) {
  return (
    <SurfaceShell config={config} testId="player-profile-surface">
      <article className="design-card timeline-card">
        <div className="card-heading-row">
          <CalendarDays size={18} aria-hidden="true" />
          <h2>Career Timeline</h2>
        </div>
        {[
          ['2018', 'World Cup breakthrough'],
          ['2022', 'Final hat-trick performance'],
          ['2026', 'Captaincy watchlist']
        ].map(([year, label]) => (
          <div className="timeline-row" key={year}>
            <strong>{year}</strong>
            <span>{label}</span>
          </div>
        ))}
      </article>
      <article className="design-card evidence-completeness-card">
        <div className="card-heading-row">
          <ShieldCheck size={18} aria-hidden="true" />
          <h2>Evidence completeness</h2>
        </div>
        <div className="completion-ring">92%<small>profile ready</small></div>
        <div className="completion-tags">
          {['Identity', 'Club', 'Attributes', 'Media', 'Match logs'].map((tag) => <span key={tag}>{tag}</span>)}
        </div>
      </article>
    </SurfaceShell>
  );
}

function ScheduleSurface({ config }: { config: PublicPageConfig }) {
  return (
    <SurfaceShell config={config} testId="match-schedule-surface">
      <article className="design-card schedule-control-card">
        <div className="card-heading-row">
          <CalendarDays size={18} aria-hidden="true" />
          <h2>Schedule controls</h2>
        </div>
        <div className="stage-filter-row">
          {['Group Stage', 'Round 32', 'Quarter-finals', 'Semi-finals', 'Final'].map((stage, index) => (
            <button className={index === 0 ? 'active' : undefined} type="button" key={stage}>{stage}</button>
          ))}
        </div>
        <div className="match-card-list compact">
          <MatchCard home="France" away="Australia" time="21:00" status="Upcoming" />
          <MatchCard home="Brazil" away="Serbia" time="18:00" status="Preview" />
        </div>
      </article>
      <article className="design-card venue-matrix-card">
        <div className="card-heading-row">
          <MapPin size={18} aria-hidden="true" />
          <h2>Venue matrix</h2>
        </div>
        <div className="venue-grid">
          {['Lusail', 'Al Bayt', 'Khalifa', 'Miami', 'Toronto', 'Mexico City'].map((venue, index) => (
            <span key={venue}><TeamMark name={venue.slice(0, 3)} />{venue}<b>{index + 2} games</b></span>
          ))}
        </div>
      </article>
    </SurfaceShell>
  );
}

function MatchDetailSurface({ config }: { config: PublicPageConfig }) {
  return (
    <SurfaceShell config={config} testId="match-detail-surface">
      <article className="design-card match-scoreboard-card">
        <div className="card-heading-row">
          <Trophy size={18} aria-hidden="true" />
          <h2>Match scoreboard</h2>
        </div>
        <div className="scoreboard-row">
          <span><TeamMark name="CAN" />Canada</span>
          <strong>2 - 1</strong>
          <span><TeamMark name="MEX" />Mexico</span>
        </div>
        <StatusBadge tone="warning">Live shell</StatusBadge>
      </article>
      <article className="design-card evidence-stack-card">
        <div className="card-heading-row">
          <ShieldCheck size={18} aria-hidden="true" />
          <h2>Evidence ledger</h2>
        </div>
        {['Score verified', 'Lineups pending', 'Event feed ready'].map((item, index) => (
          <div className="evidence-row" key={item}>
            <CheckCircle2 size={16} aria-hidden="true" />
            <span>{item}</span>
            <StatusBadge tone={index === 1 ? 'warning' : 'success'}>{index === 1 ? 'Draft' : 'Ready'}</StatusBadge>
          </div>
        ))}
      </article>
    </SurfaceShell>
  );
}

function ComparisonSurface({ config }: { config: PublicPageConfig }) {
  return (
    <SurfaceShell config={config} testId="team-comparison-surface">
      <article className="design-card comparison-matrix-card">
        <div className="card-heading-row">
          <ClipboardList size={18} aria-hidden="true" />
          <h2>Comparison matrix</h2>
        </div>
        {[
          ['Recent form', 'WWDLW', 'WDDWW', 'Argentina edge'],
          ['Expected goals', '2.18', '2.04', 'Balanced'],
          ['Press resistance', '91', '87', 'Argentina edge'],
          ['Set pieces', '76', '84', 'France edge']
        ].map(([label, left, right, verdict]) => (
          <div className="comparison-matrix-row" key={label}>
            <span>{left}</span>
            <strong>{label}<small>{verdict}</small></strong>
            <span>{right}</span>
          </div>
        ))}
      </article>
      <article className="design-card position-pk-card">
        <div className="card-heading-row">
          <Trophy size={18} aria-hidden="true" />
          <h2>Position PK</h2>
        </div>
        <div className="position-pk-grid">
          {[
            ['Attack', 'ARG +3'],
            ['Midfield', 'ARG +2'],
            ['Defense', 'FRA +2'],
            ['Goalkeeper', 'Even'],
            ['Bench', 'FRA +5'],
            ['Set pieces', 'FRA +8']
          ].map(([label, value], index) => (
            <span className={index < 2 ? 'active' : undefined} key={label}>
              {label}
              <b>{value}</b>
            </span>
          ))}
        </div>
      </article>
    </SurfaceShell>
  );
}

function BenchImpactSurface({ config }: { config: PublicPageConfig }) {
  return (
    <SurfaceShell config={config} testId="bench-impact-surface">
      <article className="design-card bench-influence-card">
        <div className="card-heading-row">
          <ShieldCheck size={18} aria-hidden="true" />
          <h2>Bench influence chart</h2>
        </div>
        <div className="bench-window-grid">
          {[
            ['0-45', 'Low', 18],
            ['46-60', 'Build', 44],
            ['61-75', 'Peak', 86],
            ['76-90', 'Hold', 52]
          ].map(([window, label, value]) => (
            <span key={window}>
              <b>{window}</b>
              <i style={{ width: `${value}%` }} />
              <small>{label}</small>
            </span>
          ))}
        </div>
      </article>
      <article className="design-card substitution-scenario-card">
        <div className="card-heading-row">
          <CalendarDays size={18} aria-hidden="true" />
          <h2>Substitution scenarios</h2>
        </div>
        {[
          ['Protect lead', 'Fresh fullback + holding midfielder', 'Low risk'],
          ['Chase goal', 'Second striker + inverted winger', 'High xT'],
          ['Tempo reset', 'Ball carrier + set-piece target', 'Balanced']
        ].map(([scenario, move, tag]) => (
          <div className="scenario-row" key={scenario}>
            <TeamMark name={scenario.slice(0, 3)} />
            <span>{scenario}<small>{move}</small></span>
            <StatusBadge tone={tag === 'High xT' ? 'success' : tag === 'Low risk' ? 'info' : 'warning'}>{tag}</StatusBadge>
          </div>
        ))}
      </article>
    </SurfaceShell>
  );
}

export function PublicPageSurface({ config }: { config: PublicPageConfig }) {
  if (config.visual === 'competition') {
    return <CompetitionSurface config={config} />;
  }

  if (config.visual === 'team') {
    return <TeamSurface config={config} />;
  }

  if (config.visual === 'player') {
    return <PlayerSurface config={config} />;
  }

  if (config.visual === 'schedule') {
    return <ScheduleSurface config={config} />;
  }

  if (config.visual === 'comparison') {
    return <ComparisonSurface config={config} />;
  }

  if (config.visual === 'bench') {
    return <BenchImpactSurface config={config} />;
  }

  return <MatchDetailSurface config={config} />;
}
