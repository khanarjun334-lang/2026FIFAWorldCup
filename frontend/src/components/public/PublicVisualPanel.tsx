import { MapPin, Trophy } from 'lucide-react';
import { type PublicVisualKind } from '../../data/platformContent';
import { StatusBadge } from '../ui/StatusBadge';
import { MatchCard } from './MatchCard';
import { TeamMark } from './TeamMark';

export function PublicVisualPanel({ kind }: { kind: PublicVisualKind }) {
  if (kind === 'competition') {
    const stages = [
      ['Group Stage', '48 Teams'],
      ['Round of 32', '32 Teams'],
      ['Round of 16', '16 Teams'],
      ['Quarter-finals', '8 Teams'],
      ['Semi-finals', '4 Teams'],
      ['Final', '1 Champion']
    ] as const;

    return (
      <section className="public-visual-panel tournament-stage-panel" aria-label="Competition board preview">
        <h2>Tournament Stages</h2>
        <div className="stage-rail">
          {stages.map(([stage, count], index) => (
            <div className={index === 0 || index === 5 ? 'stage-node active' : 'stage-node'} key={stage}>
              <Trophy size={18} aria-hidden="true" />
              <strong>{stage}</strong>
              <span>{count}</span>
            </div>
          ))}
        </div>
        <div className="host-map-card">
          <MapPin size={18} aria-hidden="true" />
          <span>United States, Canada, Mexico</span>
        </div>
      </section>
    );
  }

  if (kind === 'team') {
    return (
      <section className="public-visual-panel" aria-label="Team formation preview">
        <div className="field-pitch concept-pitch">
          {['LW', 'ST', 'RW', 'CM', 'DM', 'CM', 'LB', 'CB', 'CB', 'RB', 'GK'].map((position, index) => (
            <span key={`${position}-${index}`}>{position}</span>
          ))}
        </div>
      </section>
    );
  }

  if (kind === 'player') {
    const attributes = [
      ['Pace', 96],
      ['Shooting', 90],
      ['Passing', 84],
      ['Dribbling', 93],
      ['Physical', 80]
    ] as const;

    return (
      <section className="public-visual-panel player-editor-preview" aria-label="Player attributes preview">
        <div className="player-profile-card">
          <div className="player-portrait player-portrait-0" />
          <div>
            <h2>Kylian Mbappe</h2>
            <StatusBadge tone="success">Verified</StatusBadge>
          </div>
        </div>
        <div className="radar-list">
          {attributes.map(([label, value]) => (
            <div className="radar-row" key={label}>
              <span>{label}</span>
              <div><i style={{ width: `${value}%` }} /></div>
              <strong>{value}</strong>
            </div>
          ))}
        </div>
      </section>
    );
  }

  if (kind === 'schedule') {
    return (
      <section className="public-visual-panel" aria-label="Schedule card preview">
        <div className="date-strip">
          {['Jun 11', 'Jun 12', 'Jun 13', 'Jun 14', 'Jun 15'].map((date, index) => (
            <span className={index === 2 ? 'active' : undefined} key={date}>{date}</span>
          ))}
        </div>
        <div className="match-card-list">
          <MatchCard home="Canada" away="Mexico" time="20:00" status="Published" />
          <MatchCard home="USA" away="Germany" time="22:30" status="Preview" />
        </div>
      </section>
    );
  }

  if (kind === 'comparison') {
    return (
      <section className="public-visual-panel comparison-preview-panel" aria-label="Team comparison preview">
        <div className="comparison-hero-row">
          <article>
            <TeamMark name="ARG" />
            <div>
              <span>Argentina</span>
              <strong>92</strong>
            </div>
          </article>
          <b>VS</b>
          <article>
            <TeamMark name="FRA" />
            <div>
              <span>France</span>
              <strong>91</strong>
            </div>
          </article>
        </div>
        <div className="comparison-signal-grid">
          {[
            ['Attack', 94, 91],
            ['Midfield', 89, 87],
            ['Defense', 84, 86],
            ['Bench depth', 78, 83]
          ].map(([label, home, away]) => (
            <div className="comparison-signal-row" key={label}>
              <strong>{home}</strong>
              <span>{label}</span>
              <strong>{away}</strong>
            </div>
          ))}
        </div>
        <StatusBadge tone="success">91% verified comparison</StatusBadge>
      </section>
    );
  }

  if (kind === 'bench') {
    return (
      <section className="public-visual-panel bench-preview-panel" aria-label="Bench impact preview">
        <h2>Bench Impact</h2>
        <div className="bench-impact-chart">
          {[
            ['60-65', 42],
            ['66-70', 72],
            ['71-75', 88],
            ['76-80', 61],
            ['81-90', 54]
          ].map(([window, value]) => (
            <span key={window}>
              <i style={{ height: `${value}%` }} />
              <b>{window}</b>
            </span>
          ))}
        </div>
        <div className="bench-impact-list">
          {[
            ['L. Martinez', '+1.8 xT', 'Goal threat'],
            ['O. Giroud', '+1.4 xT', 'Aerial edge'],
            ['G. Reyna', '+1.1 xT', 'Chance creation']
          ].map(([name, score, role]) => (
            <article key={name}>
              <TeamMark name={name.slice(0, 3)} />
              <span>{name}<small>{role}</small></span>
              <strong>{score}</strong>
            </article>
          ))}
        </div>
      </section>
    );
  }

  return (
    <section className="public-visual-panel" aria-label="Match detail preview">
      <div className="match-detail-board">
        <div><h3>Canada</h3><strong>2</strong></div>
        <div><span>72'</span><StatusBadge tone="warning">Live shell</StatusBadge></div>
        <div><h3>Mexico</h3><strong>1</strong></div>
      </div>
      <ol className="event-timeline">
        <li><span>18'</span> Goal confirmed</li>
        <li><span>44'</span> Yellow card</li>
        <li><span>63'</span> Substitution</li>
      </ol>
    </section>
  );
}
