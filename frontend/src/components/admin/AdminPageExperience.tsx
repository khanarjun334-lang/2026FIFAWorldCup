import {
  AlertTriangle,
  ArrowRight,
  CheckCircle2,
  CircleDot,
  Clock3,
  DatabaseZap,
  FileText,
  GitBranch,
  Grip,
  Link2,
  LockKeyhole,
  PlayCircle,
  Radar,
  ShieldCheck,
  SlidersHorizontal,
  Target,
  TerminalSquare,
  UploadCloud,
  UsersRound,
  type LucideIcon
} from 'lucide-react';
import { type AdminPageConfig, type StatusTone } from '../../data/platformContent';
import { Button } from '../ui/Button';
import { StatusBadge } from '../ui/StatusBadge';

type ExperienceMode =
  | 'pipeline'
  | 'scheduler'
  | 'log'
  | 'decision'
  | 'arbitration'
  | 'graph'
  | 'structure'
  | 'formation'
  | 'attribute'
  | 'timeline'
  | 'evidence'
  | 'source'
  | 'rules'
  | 'release'
  | 'audit'
  | 'permissions'
  | 'settings'
  | 'monitoring'
  | 'workflow';

type ExperienceItem = {
  label: string;
  meta: string;
  tone: StatusTone;
  value: string;
};

type ExperienceBlueprint = {
  action: string;
  icon: LucideIcon;
  items: ExperienceItem[];
  markers: [string, string];
  mode: ExperienceMode;
  subtitle: string;
  title: string;
};

const experienceBlueprints: Record<string, ExperienceBlueprint> = {
  'Data Operations': {
    action: 'Tune pipeline',
    icon: DatabaseZap,
    markers: ['Pipeline command board', 'Retry recommendation'],
    mode: 'pipeline',
    subtitle: 'Coordinate fetch, parse, validate, deduplicate, index, and handoff states before publication.',
    title: 'Pipeline command board',
    items: [
      { label: 'Fetch', meta: 'Official fixture feed', tone: 'success', value: '99.2%' },
      { label: 'Parse', meta: 'Roster payload drift', tone: 'warning', value: '3 warnings' },
      { label: 'Validate', meta: 'Schema gate', tone: 'success', value: 'Clean' },
      { label: 'Index', meta: 'Public search package', tone: 'info', value: 'Queued' }
    ]
  },
  'Ingestion Tasks': {
    action: 'Trigger run',
    icon: Clock3,
    markers: ['Task scheduler board', 'Dead letter watch'],
    mode: 'scheduler',
    subtitle: 'Schedule, pause, retry, and inspect source ingestion tasks without leaving the operations flow.',
    title: 'Task scheduler board',
    items: [
      { label: 'FIFA fixture pull', meta: 'Every 10 minutes', tone: 'success', value: 'Enabled' },
      { label: 'Squad crawler', meta: 'Manual review required', tone: 'warning', value: 'Paused' },
      { label: 'Venue import', meta: 'Nightly at 02:00', tone: 'info', value: 'Queued' }
    ]
  },
  'Ingestion Run Log': {
    action: 'Retry failed rows',
    icon: TerminalSquare,
    markers: ['Live log console', 'WARN schema drift'],
    mode: 'log',
    subtitle: 'Trace each run through fetch, transform, diff, warning, and review-handoff checkpoints.',
    title: 'Live log console',
    items: [
      { label: '09:12:04', meta: 'INFO fetch complete: 104 fixtures', tone: 'success', value: '200' },
      { label: '09:12:08', meta: 'WARN schema drift on rosterPayload.height', tone: 'warning', value: 'WARN schema drift' },
      { label: '09:12:11', meta: 'INFO handoff created 7 review candidates', tone: 'info', value: '7 tasks' }
    ]
  },
  'Fact Review Detail': {
    action: 'Approve fact',
    icon: ShieldCheck,
    markers: ['Fact evidence decision', 'Approve with audit note'],
    mode: 'decision',
    subtitle: 'Review the candidate fact, source chain, conflict hints, and audit note in a single decision surface.',
    title: 'Fact evidence decision',
    items: [
      { label: 'Candidate value', meta: 'EUR180.0M from trusted source', tone: 'warning', value: 'Changed' },
      { label: 'Official support', meta: 'FIFA profile confirms player identity', tone: 'success', value: '96/100' },
      { label: 'Audit requirement', meta: 'Approve with audit note', tone: 'info', value: 'Required' }
    ]
  },
  'Conflict Center': {
    action: 'Resolve conflict',
    icon: AlertTriangle,
    markers: ['Source arbitration board', 'Recommended canonical value'],
    mode: 'arbitration',
    subtitle: 'Compare candidate values by reliability, freshness, impact, and publication risk before choosing a canonical value.',
    title: 'Source arbitration board',
    items: [
      { label: 'Transfermarkt', meta: 'Updated 18m ago', tone: 'success', value: 'EUR180.0M' },
      { label: "L'Equipe", meta: 'Updated 3h ago', tone: 'warning', value: 'EUR160.0M' },
      { label: 'Model recommendation', meta: 'Recommended canonical value', tone: 'info', value: 'EUR180.0M' }
    ]
  },
  'Entity Management': {
    action: 'Open entity',
    icon: Link2,
    markers: ['Entity relationship graph', 'Merge candidate queue'],
    mode: 'graph',
    subtitle: 'Maintain canonical entities, aliases, duplicate candidates, and cross-entity relationships.',
    title: 'Entity relationship graph',
    items: [
      { label: 'Argentina', meta: 'Team to squad to match facts', tone: 'success', value: 'Canonical' },
      { label: 'Hard Rock Stadium', meta: 'Venue alias review', tone: 'warning', value: '2 aliases' },
      { label: 'Duplicate player group', meta: 'Merge candidate queue', tone: 'danger', value: 'Open' }
    ]
  },
  'Competition Management': {
    action: 'Save structure',
    icon: GitBranch,
    markers: ['Tournament structure editor', 'Host venue allocation'],
    mode: 'structure',
    subtitle: 'Edit tournament metadata, group matrix, knockout shell, venue allocation, and publication readiness.',
    title: 'Tournament structure editor',
    items: [
      { label: 'Group matrix', meta: 'A-H seeded groups', tone: 'success', value: '48 teams' },
      { label: 'Knockout shell', meta: 'Round of 32 to final', tone: 'info', value: '6 stages' },
      { label: 'Venues', meta: 'Host venue allocation', tone: 'warning', value: '3 pending' }
    ]
  },
  'Team Editor': {
    action: 'Save lineup',
    icon: Grip,
    markers: ['Formation canvas', 'Bench & evidence drawer'],
    mode: 'formation',
    subtitle: 'Maintain team profile, visual formation, roster links, bench readiness, and publish checks.',
    title: 'Formation canvas',
    items: [
      { label: '4-3-3', meta: 'Drag starters across the pitch', tone: 'success', value: '11 starters' },
      { label: 'Bench', meta: 'Bench & evidence drawer', tone: 'warning', value: '3 gaps' },
      { label: 'Preview', meta: 'Public team page impact', tone: 'info', value: 'Ready' }
    ]
  },
  'Player Editor': {
    action: 'Save attributes',
    icon: SlidersHorizontal,
    markers: ['Attribute sliders', 'Poster crop preview'],
    mode: 'attribute',
    subtitle: 'Edit player identity, poster media, attributes, role tags, career records, and evidence requirements.',
    title: 'Attribute sliders',
    items: [
      { label: 'Pace', meta: 'Sprint profile evidence linked', tone: 'success', value: '86' },
      { label: 'Passing', meta: 'Needs second tactical source', tone: 'warning', value: '94' },
      { label: 'Media', meta: 'Poster crop preview', tone: 'info', value: '4:5' }
    ]
  },
  'Match Editor': {
    action: 'Validate match',
    icon: Target,
    markers: ['Event timeline builder', 'Lineup validation'],
    mode: 'timeline',
    subtitle: 'Manage match header, lineups, event sequence, score state, statistics, and evidence links.',
    title: 'Event timeline builder',
    items: [
      { label: 'Lineups', meta: 'Lineup validation', tone: 'warning', value: 'Draft' },
      { label: 'Events', meta: 'Goal, card, substitution, VAR rail', tone: 'info', value: '8 slots' },
      { label: 'Stats', meta: 'Possession and shot package', tone: 'success', value: 'Ready' }
    ]
  },
  'Evidence Library': {
    action: 'Attach evidence',
    icon: FileText,
    markers: ['Evidence browser', 'Structured extraction preview'],
    mode: 'evidence',
    subtitle: 'Search source artifacts, inspect snapshots, compare extracted fields, and link evidence to facts.',
    title: 'Evidence browser',
    items: [
      { label: 'Official lineup PDF', meta: 'Structured extraction preview', tone: 'warning', value: 'Needs citation' },
      { label: 'Venue archive', meta: 'Snapshot stored', tone: 'success', value: 'Trusted' },
      { label: 'Media pack', meta: 'Checksum waiting', tone: 'info', value: 'Queued' }
    ]
  },
  'Source Management': {
    action: 'Update source',
    icon: ShieldCheck,
    markers: ['Source reliability matrix', 'Adapter coverage grid'],
    mode: 'source',
    subtitle: 'Govern source trust tier, freshness, adapter coverage, robots policy, and ownership.',
    title: 'Source reliability matrix',
    items: [
      { label: 'FIFA Official', meta: 'Adapter coverage grid', tone: 'success', value: '99.2%' },
      { label: 'Transfermarkt', meta: 'Profile crawler monitored', tone: 'info', value: '98.0%' },
      { label: 'Regional venue feed', meta: 'Ownership review', tone: 'warning', value: 'Watch' }
    ]
  },
  'Rules Management': {
    action: 'Test rule',
    icon: LockKeyhole,
    markers: ['Rule condition builder', 'Impact simulation'],
    mode: 'rules',
    subtitle: 'Design validation gates, source weights, auto-review thresholds, and publish blockers.',
    title: 'Rule condition builder',
    items: [
      { label: 'Auto approve', meta: 'Trust >= 95 and no conflict', tone: 'success', value: 'Enabled' },
      { label: 'Manual review', meta: 'Impact simulation', tone: 'warning', value: 'Tuning' },
      { label: 'Publish gate', meta: 'Blocks unresolved conflicts', tone: 'danger', value: 'Strict' }
    ]
  },
  'Publication Management': {
    action: 'Generate preview',
    icon: UploadCloud,
    markers: ['Release candidate board', 'Rollback rehearsal'],
    mode: 'release',
    subtitle: 'Prepare release candidates, preview public impact, track approval chain, and rehearse rollback.',
    title: 'Release candidate board',
    items: [
      { label: 'Fixture update', meta: 'Ready for preview', tone: 'success', value: '104 changes' },
      { label: 'Squad refresh', meta: 'Blocked by evidence gap', tone: 'danger', value: 'Blocked' },
      { label: 'Rollback', meta: 'Rollback rehearsal', tone: 'warning', value: 'Prepared' }
    ]
  },
  'Audit Log': {
    action: 'Export audit',
    icon: FileText,
    markers: ['Audit diff inspector', 'Trace chain'],
    mode: 'audit',
    subtitle: 'Trace critical operations with actor, role, entity, field diff, trace id, and approval chain.',
    title: 'Audit diff inspector',
    items: [
      { label: 'Review approved', meta: 'Trace chain trace-review-102', tone: 'success', value: 'Recorded' },
      { label: 'Rollback opened', meta: 'Before and after values captured', tone: 'warning', value: 'Open' },
      { label: 'Permission changed', meta: 'Security role matrix updated', tone: 'info', value: 'Recorded' }
    ]
  },
  'Users & Permissions': {
    action: 'Invite user',
    icon: UsersRound,
    markers: ['Permission matrix', 'MFA enforcement'],
    mode: 'permissions',
    subtitle: 'Manage admin users, role grants, permission boundaries, invite state, MFA, and access review.',
    title: 'Permission matrix',
    items: [
      { label: 'Data Admin', meta: 'Full data governance', tone: 'success', value: '8 users' },
      { label: 'Reviewer', meta: 'Review queue and conflict center', tone: 'info', value: '14 users' },
      { label: 'MFA', meta: 'MFA enforcement', tone: 'warning', value: '2 pending' }
    ]
  },
  'System Settings': {
    action: 'Save settings',
    icon: LockKeyhole,
    markers: ['Environment controls', 'Danger confirmation zone'],
    mode: 'settings',
    subtitle: 'Configure environment, cache, upload limits, alerting, API throttles, security policy, and feature flags.',
    title: 'Environment controls',
    items: [
      { label: 'Public cache', meta: '15 minute max age', tone: 'success', value: 'Enabled' },
      { label: 'Upload limit', meta: 'PDF and images up to 25MB', tone: 'info', value: '25MB' },
      { label: 'Danger', meta: 'Danger confirmation zone', tone: 'danger', value: 'Guarded' }
    ]
  },
  'Monitoring & Reports': {
    action: 'Export report',
    icon: Radar,
    markers: ['SLA trend wall', 'Report export center'],
    mode: 'monitoring',
    subtitle: 'Track health metrics, SLA trends, alert activity, source reliability, and scheduled reports.',
    title: 'SLA trend wall',
    items: [
      { label: 'Public API', meta: 'P95 latency', tone: 'success', value: '148ms' },
      { label: 'Review SLA', meta: 'Report export center', tone: 'warning', value: '92%' },
      { label: 'Queue depth', meta: 'Dead letters and warnings', tone: 'info', value: '3' }
    ]
  },
  'Workflow Automation': {
    action: 'Test workflow',
    icon: GitBranch,
    markers: ['Workflow node canvas', 'Test run panel'],
    mode: 'workflow',
    subtitle: 'Build trigger, condition, AI confidence, human review, publish gate, and error-path automation.',
    title: 'Workflow node canvas',
    items: [
      { label: 'Trigger', meta: 'Conflict severity changed', tone: 'success', value: 'Active' },
      { label: 'Condition', meta: 'Trust score below threshold', tone: 'warning', value: '< 90' },
      { label: 'Run', meta: 'Test run panel', tone: 'info', value: 'Ready' }
    ]
  }
};

function toneIcon(tone: StatusTone) {
  if (tone === 'success') return CheckCircle2;
  if (tone === 'danger') return AlertTriangle;
  if (tone === 'warning') return AlertTriangle;
  return CircleDot;
}

function ExperienceRows({ items }: { items: ExperienceItem[] }) {
  return (
    <div className="admin-experience-rows">
      {items.map((item) => {
        const Icon = toneIcon(item.tone);
        return (
          <article className={`admin-experience-row admin-experience-row-${item.tone}`} key={item.label}>
            <Icon size={18} aria-hidden="true" />
            <span>
              <b>{item.label}</b>
              <small>{item.meta}</small>
            </span>
            <StatusBadge tone={item.tone}>{item.value}</StatusBadge>
          </article>
        );
      })}
    </div>
  );
}

function PipelineBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="pipeline-board">
      {blueprint.items.map((item, index) => (
        <article key={item.label}>
          <span>{String(index + 1).padStart(2, '0')}</span>
          <strong>{item.label}</strong>
          <small>{item.meta}</small>
          <i style={{ width: `${index === 1 ? 68 : 92}%` }} />
        </article>
      ))}
    </div>
  );
}

function SchedulerBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="scheduler-board">
      {blueprint.items.map((item) => (
        <article key={item.label}>
          <div>
            <strong>{item.label}</strong>
            <small>{item.meta}</small>
          </div>
          <StatusBadge tone={item.tone}>{item.value}</StatusBadge>
        </article>
      ))}
      <div className="dead-letter-watch">
        <AlertTriangle size={18} aria-hidden="true" />
        <b>Dead letter watch</b>
        <span>0 unhandled payloads</span>
      </div>
    </div>
  );
}

function LogConsole({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="log-console" aria-label="Ingestion run log console">
      {blueprint.items.map((item) => (
        <p key={item.meta}>
          <span>{item.label}</span>
          <b className={`log-${item.tone}`}>{item.value}</b>
          {item.meta}
        </p>
      ))}
    </div>
  );
}

function DecisionSurface({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="decision-surface">
      <ExperienceRows items={blueprint.items} />
      <aside>
        <strong>Decision controls</strong>
        <textarea aria-label="Audit note" defaultValue="Approve with audit note after second high-trust source confirms the candidate value." />
        <div className="decision-actions">
          <Button variant="success" icon={CheckCircle2}>Approve</Button>
          <Button variant="secondary" icon={FileText}>Request evidence</Button>
          <Button variant="danger" icon={AlertTriangle}>Reject</Button>
        </div>
      </aside>
    </div>
  );
}

function ArbitrationBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="arbitration-board">
      {blueprint.items.map((item) => (
        <article key={item.label}>
          <strong>{item.label}</strong>
          <b>{item.value}</b>
          <small>{item.meta}</small>
          <StatusBadge tone={item.tone}>{item.tone}</StatusBadge>
        </article>
      ))}
    </div>
  );
}

function GraphBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="entity-graph-board">
      {blueprint.items.map((item, index) => (
        <article key={item.label}>
          <span>{index === 0 ? 'Core' : index === 1 ? 'Alias' : 'Merge'}</span>
          <strong>{item.label}</strong>
          <small>{item.meta}</small>
          <StatusBadge tone={item.tone}>{item.value}</StatusBadge>
        </article>
      ))}
    </div>
  );
}

function StructureBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="structure-board">
      <div className="group-matrix">
        {['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'].map((group) => <span key={group}>Group {group}</span>)}
      </div>
      <ExperienceRows items={blueprint.items} />
    </div>
  );
}

function FormationCanvas({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="admin-formation-canvas">
      <div className="admin-pitch">
        {['GK', 'LB', 'CB', 'CB', 'RB', 'CM', 'CM', 'CM', 'LW', 'ST', 'RW'].map((position, index) => (
          <span key={`${position}-${index}`}>{position}</span>
        ))}
      </div>
      <ExperienceRows items={blueprint.items} />
    </div>
  );
}

function AttributeEditor({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="attribute-editor">
      <div className="poster-preview">
        <span>Poster crop preview</span>
        <strong>10</strong>
      </div>
      <div className="attribute-sliders">
        {blueprint.items.map((item, index) => (
          <label key={item.label}>
            <span>{item.label}<b>{item.value}</b></span>
            <input aria-label={`${item.label} value`} readOnly type="range" value={index === 1 ? 94 : index === 2 ? 80 : 86} />
          </label>
        ))}
      </div>
    </div>
  );
}

function EventTimeline({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="event-builder">
      <div className="event-timeline">
        {['00 Kickoff', '23 Goal', '45 VAR', '68 Sub', '90 FT'].map((event) => <span key={event}>{event}</span>)}
      </div>
      <ExperienceRows items={blueprint.items} />
    </div>
  );
}

function GovernanceBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="governance-board">
      <ExperienceRows items={blueprint.items} />
      <aside>
        <strong>{blueprint.markers[1]}</strong>
        <p>{blueprint.mode === 'rules' ? 'Run the rule against recent review decisions before enabling it.' : 'Inspect field-level mapping, source trust, and linked publication impact.'}</p>
      </aside>
    </div>
  );
}

function ReleaseBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="release-board">
      {blueprint.items.map((item) => (
        <article key={item.label}>
          <StatusBadge tone={item.tone}>{item.value}</StatusBadge>
          <strong>{item.label}</strong>
          <small>{item.meta}</small>
          <Button variant={item.tone === 'danger' ? 'danger' : 'secondary'}>{item.tone === 'danger' ? 'Review blockers' : 'Preview'}</Button>
        </article>
      ))}
    </div>
  );
}

function AuditBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="audit-board">
      {blueprint.items.map((item) => (
        <article key={item.label}>
          <span>{item.label}</span>
          <b>{item.value}</b>
          <small>{item.meta}</small>
        </article>
      ))}
    </div>
  );
}

function PermissionBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="permission-board">
      {blueprint.items.map((item) => (
        <article key={item.label}>
          <strong>{item.label}</strong>
          <small>{item.meta}</small>
          <StatusBadge tone={item.tone}>{item.value}</StatusBadge>
        </article>
      ))}
    </div>
  );
}

function SettingsBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="settings-board">
      {blueprint.items.map((item) => (
        <label key={item.label}>
          <span>
            <b>{item.label}</b>
            <small>{item.meta}</small>
          </span>
          <input aria-label={`${item.label} enabled`} checked={item.tone !== 'danger'} readOnly type="checkbox" />
        </label>
      ))}
    </div>
  );
}

function MonitoringBoard({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="monitoring-board">
      {blueprint.items.map((item, index) => (
        <article key={item.label}>
          <strong>{item.label}</strong>
          <span style={{ height: `${58 + index * 18}px` }} />
          <b>{item.value}</b>
          <small>{item.meta}</small>
        </article>
      ))}
    </div>
  );
}

function WorkflowCanvas({ blueprint }: { blueprint: ExperienceBlueprint }) {
  return (
    <div className="workflow-canvas">
      {blueprint.items.map((item, index) => (
        <article key={item.label}>
          <PlayCircle size={18} aria-hidden="true" />
          <strong>{item.label}</strong>
          <small>{item.meta}</small>
          <StatusBadge tone={item.tone}>{item.value}</StatusBadge>
          {index < blueprint.items.length - 1 && <ArrowRight size={16} aria-hidden="true" />}
        </article>
      ))}
    </div>
  );
}

function renderExperienceBody(blueprint: ExperienceBlueprint) {
  switch (blueprint.mode) {
    case 'pipeline':
      return <PipelineBoard blueprint={blueprint} />;
    case 'scheduler':
      return <SchedulerBoard blueprint={blueprint} />;
    case 'log':
      return <LogConsole blueprint={blueprint} />;
    case 'decision':
      return <DecisionSurface blueprint={blueprint} />;
    case 'arbitration':
      return <ArbitrationBoard blueprint={blueprint} />;
    case 'graph':
      return <GraphBoard blueprint={blueprint} />;
    case 'structure':
      return <StructureBoard blueprint={blueprint} />;
    case 'formation':
      return <FormationCanvas blueprint={blueprint} />;
    case 'attribute':
      return <AttributeEditor blueprint={blueprint} />;
    case 'timeline':
      return <EventTimeline blueprint={blueprint} />;
    case 'evidence':
    case 'source':
    case 'rules':
      return <GovernanceBoard blueprint={blueprint} />;
    case 'release':
      return <ReleaseBoard blueprint={blueprint} />;
    case 'audit':
      return <AuditBoard blueprint={blueprint} />;
    case 'permissions':
      return <PermissionBoard blueprint={blueprint} />;
    case 'settings':
      return <SettingsBoard blueprint={blueprint} />;
    case 'monitoring':
      return <MonitoringBoard blueprint={blueprint} />;
    case 'workflow':
      return <WorkflowCanvas blueprint={blueprint} />;
  }
}

export function AdminPageExperience({ config }: { config: AdminPageConfig }) {
  const blueprint = experienceBlueprints[config.title];

  if (!blueprint) {
    return null;
  }

  const Icon = blueprint.icon;

  return (
    <section className={`admin-page-experience admin-page-experience-${blueprint.mode}`} data-testid="admin-page-experience">
      <header className="admin-experience-header">
        <div>
          <p className="eyebrow">{blueprint.markers[0]}</p>
          <h2>{blueprint.title}</h2>
          <span>{blueprint.subtitle}</span>
        </div>
        <div className="admin-experience-actions">
          <StatusBadge tone="info">{blueprint.markers[1]}</StatusBadge>
          <Button icon={Icon}>{blueprint.action}</Button>
        </div>
      </header>
      {renderExperienceBody(blueprint)}
    </section>
  );
}
