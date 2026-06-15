import { MapPin, Trophy } from 'lucide-react';
import { type PublicVisualKind } from '../../data/platformContent';
import { StatusBadge } from '../ui/StatusBadge';
import { MatchCard } from './MatchCard';

export function PublicVisualPanel({ kind }: { kind: PublicVisualKind }) {
  if (kind === 'competition') {
    return (
      <section className="public-visual-panel tournament-stage-panel" aria-label="Competition board preview">
        <h2>Tournament Stages</h2>
        <div className="stage-rail">
          {['Group Stage', 'Round of 32', 'Round of 16', 'Quarter-finals', 'Semi-finals', 'Final'].map((stage, index) => (
            <div className={index === 0 || index === 5 ? 'stage-node active' : 'stage-node'} key={stage}>
              <Trophy size={18} aria-hidden="true" />
              <strong>{stage}</strong>
              <span>{index === 0 ? '48 Teams' : index === 5 ? '1 Champion' : `${32 / Math.max(index, 1)} Teams`}</span>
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
