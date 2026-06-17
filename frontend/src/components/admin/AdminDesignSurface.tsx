import {
  AlertTriangle,
  Boxes,
  CalendarClock,
  CheckCircle2,
  ClipboardCheck,
  DatabaseZap,
  FileClock,
  FileSearch,
  GitBranch,
  LayoutDashboard,
  ListFilter,
  LockKeyhole,
  Radar,
  Settings2,
  ShieldCheck,
  SlidersHorizontal,
  TerminalSquare,
  UsersRound
} from 'lucide-react';
import { type AdminPageConfig } from '../../data/platformContent';

type AdminSurfaceSection = {
  title: string;
  items: string[];
};

type AdminSurfaceBlueprint = {
  testId: string;
  icon: typeof LayoutDashboard;
  sections: [AdminSurfaceSection, AdminSurfaceSection];
};

const adminSurfaceBlueprints: Record<string, AdminSurfaceBlueprint> = {
  'Data Operations': {
    testId: 'admin-data-operations-surface',
    icon: DatabaseZap,
    sections: [
      { title: 'Pipeline stages', items: ['Fetch', 'Parse', 'Validate', 'Deduplicate', 'Index'] },
      { title: 'Source health', items: ['FIFA Official 99.2%', 'Roster crawler paused', 'Venue feed queued'] }
    ]
  },
  'Ingestion Tasks': {
    testId: 'admin-ingestion-tasks-surface',
    icon: CalendarClock,
    sections: [
      { title: 'Task filters', items: ['Source type', 'Pipeline', 'Status', 'Time window'] },
      { title: 'Queue health', items: ['3 queued', '1 paused', '0 dead letters'] }
    ]
  },
  'Ingestion Run Log': {
    testId: 'admin-ingestion-run-log-surface',
    icon: TerminalSquare,
    sections: [
      { title: 'Run timeline', items: ['Fetch complete', 'Normalize complete', 'Diff needs review'] },
      { title: 'Log console', items: ['worker-03 connected', 'schema drift warning', 'handoff to review'] }
    ]
  },
  'Fact Review Detail': {
    testId: 'admin-fact-review-detail-surface',
    icon: ClipboardCheck,
    sections: [
      { title: 'Evidence chain', items: ['Official feed', 'Trusted source', 'Media citation'] },
      { title: 'Decision panel', items: ['Approve', 'Reject', 'Request evidence', 'Mark conflict'] }
    ]
  },
  'Conflict Center': {
    testId: 'admin-conflict-center-surface',
    icon: AlertTriangle,
    sections: [
      { title: 'Candidate values', items: ['EUR180.0M', 'EUR160.0M', 'EUR175.0M'] },
      { title: 'Impact analysis', items: ['Player profile', 'Team squad card', 'Publication package'] }
    ]
  },
  'Entity Management': {
    testId: 'admin-entity-management-surface',
    icon: Boxes,
    sections: [
      { title: 'Entity type filters', items: ['Competitions', 'Teams', 'Players', 'Matches', 'Venues'] },
      { title: 'Relationship graph', items: ['Team to squad', 'Player to facts', 'Match to venue'] }
    ]
  },
  'Competition Management': {
    testId: 'admin-competition-management-surface',
    icon: GitBranch,
    sections: [
      { title: 'Group A-H matrix', items: ['Group A ready', 'Group B draft', 'Tiebreaker locked'] },
      { title: 'Knockout preview', items: ['Round of 32 shell', 'Quarter final slots', 'Final venue assigned'] }
    ]
  },
  'Team Editor': {
    testId: 'admin-team-editor-surface',
    icon: Radar,
    sections: [
      { title: 'Formation editor', items: ['4-2-3-1', 'Drag starters', 'Bench readiness'] },
      { title: 'Roster drawer', items: ['26 players', '3 injuries', '5 evidence gaps'] }
    ]
  },
  'Player Editor': {
    testId: 'admin-player-editor-surface',
    icon: SlidersHorizontal,
    sections: [
      { title: 'Attribute editor', items: ['Pace 96', 'Shooting 90', 'Passing 84', 'Physical 80'] },
      { title: 'Career records', items: ['Club history', 'National caps', 'Tournament logs'] }
    ]
  },
  'Match Editor': {
    testId: 'admin-match-editor-surface',
    icon: LayoutDashboard,
    sections: [
      { title: 'Lineup builder', items: ['Home XI', 'Away XI', 'Substitutes', 'Unavailable'] },
      { title: 'Event timeline editor', items: ['Goals', 'Cards', 'Substitutions', 'VAR checks'] }
    ]
  },
  'Evidence Library': {
    testId: 'admin-evidence-library-surface',
    icon: FileSearch,
    sections: [
      { title: 'Evidence search', items: ['URL', 'Document', 'Snapshot', 'Citation'] },
      { title: 'Source types', items: ['Official', 'Media', 'Provider', 'Archive'] }
    ]
  },
  'Source Management': {
    testId: 'admin-source-management-surface',
    icon: ShieldCheck,
    sections: [
      { title: 'Source reliability', items: ['Trust tier', 'Freshness', 'Conflict rate'] },
      { title: 'Adapter coverage', items: ['Fixtures', 'Squads', 'Venues', 'Stats'] }
    ]
  },
  'Rules Management': {
    testId: 'admin-rules-management-surface',
    icon: Settings2,
    sections: [
      { title: 'Rule thresholds', items: ['Auto approve 95+', 'Manual review 70-94', 'Reject below 40'] },
      { title: 'Conflict weights', items: ['Official source 60%', 'Provider 25%', 'Media 15%'] }
    ]
  },
  'Publication Management': {
    testId: 'admin-publication-management-surface',
    icon: CheckCircle2,
    sections: [
      { title: 'Publication candidates', items: ['Fixture update', 'Squad refresh', 'Evidence patch'] },
      { title: 'Rollback plan', items: ['Previous snapshot', 'Diff summary', 'Audit reason'] }
    ]
  },
  'Monitoring & Reports': {
    testId: 'admin-monitoring-reports-surface',
    icon: Radar,
    sections: [
      { title: 'Service health', items: ['Public API 99.9%', 'Ingestion p95 148ms', 'Review SLA 92%', 'Queue depth 3'] },
      { title: 'Report exports', items: ['Daily data quality PDF', 'Source freshness CSV', 'Publication audit bundle'] }
    ]
  },
  'Workflow Automation': {
    testId: 'admin-workflow-automation-surface',
    icon: GitBranch,
    sections: [
      { title: 'Workflow canvas', items: ['Trigger', 'Condition', 'Reviewer assignment', 'Publish gate'] },
      { title: 'Automation runs', items: ['Conflict routed', 'Fixture report drafted', 'Adapter retry completed'] }
    ]
  },
  'Audit Log': {
    testId: 'admin-audit-log-surface',
    icon: FileClock,
    sections: [
      { title: 'Audit filters', items: ['Date', 'Actor', 'Entity', 'Severity'] },
      { title: 'Field diff', items: ['Before value', 'After value', 'Approval chain'] }
    ]
  },
  'Users & Permissions': {
    testId: 'admin-users-permissions-surface',
    icon: UsersRound,
    sections: [
      { title: 'Role matrix', items: ['Data Admin', 'Reviewer', 'Publisher', 'Auditor'] },
      { title: 'MFA status', items: ['Active admins', 'Pending invites', 'Limited accounts'] }
    ]
  },
  'System Settings': {
    testId: 'admin-system-settings-surface',
    icon: LockKeyhole,
    sections: [
      { title: 'Feature flags', items: ['Public cache', 'Review SLA alerts', 'Preview publish'] },
      { title: 'Danger zone', items: ['Reset cache', 'Disable source', 'Rollback window'] }
    ]
  }
};

export function AdminDesignSurface({ config }: { config: AdminPageConfig }) {
  const blueprint = adminSurfaceBlueprints[config.title];

  if (!blueprint) {
    return null;
  }

  const Icon = blueprint.icon;

  return (
    <section className="admin-design-surface" data-testid={blueprint.testId}>
      <div className="admin-design-title">
        <Icon size={22} aria-hidden="true" />
        <div>
          <h2>{config.title} workspace</h2>
          <span>Static shell, ready for typed API binding</span>
        </div>
      </div>
      {blueprint.sections.map((section, sectionIndex) => (
        <article className="admin-design-card" key={section.title}>
          <div className="admin-design-card-header">
            <ListFilter size={18} aria-hidden="true" />
            <h2>{section.title}</h2>
          </div>
          <div className={sectionIndex === 0 ? 'admin-design-lane-grid' : 'admin-design-evidence-list'}>
            {section.items.map((item, itemIndex) => (
              <span key={item}>
                <b>{String(itemIndex + 1).padStart(2, '0')}</b>
                {item}
              </span>
            ))}
          </div>
        </article>
      ))}
    </section>
  );
}
