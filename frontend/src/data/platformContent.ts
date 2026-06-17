import {
  Activity,
  AlertTriangle,
  CalendarDays,
  CloudUpload,
  Database,
  FileSearch,
  Globe2,
  Home,
  Layers,
  ListChecks,
  Medal,
  Send,
  Settings,
  ShieldCheck,
  Trophy,
  Users,
  type LucideIcon
} from 'lucide-react';

export type MetricTone = 'success' | 'warning' | 'danger' | 'info' | 'neutral';
export type StatusTone = 'success' | 'warning' | 'danger' | 'info' | 'neutral';
export type PublicVisualKind = 'competition' | 'team' | 'player' | 'schedule' | 'match' | 'comparison' | 'bench';

export type RouteItem = {
  end?: boolean;
  icon: LucideIcon;
  label: string;
  path: string;
};

export type PublicModule = {
  body: string;
  meta: string;
  title: string;
};

export type PublicPageConfig = {
  title: string;
  eyebrow: string;
  summary: string;
  visual: PublicVisualKind;
  metrics: Array<{
    label: string;
    value: string;
    trend: string;
    tone: MetricTone;
  }>;
  modules: PublicModule[];
};

export type AdminRow = {
  id: string | number;
  item: string;
  owner: string;
  status: string;
  tone: StatusTone;
};

export type AdminPageConfig = {
  title: string;
  eyebrow: string;
  description: string;
  primaryAction: string;
  metrics: Array<{
    label: string;
    value: string;
    trend: string;
    tone: MetricTone;
  }>;
  tableTitle: string;
  rows: AdminRow[];
  detailTitle: string;
  detailItems: string[];
};

export const publicRoutes: RouteItem[] = [
  { path: '/', label: 'Home', end: true, icon: Home },
  { path: '/competitions/1', label: 'Competition', icon: Trophy },
  { path: '/teams/10', label: 'Teams', icon: Users },
  { path: '/players/100', label: 'Players', icon: Medal },
  { path: '/matches', label: 'Matches', icon: CalendarDays },
  { path: '/compare', label: 'Compare', icon: Layers },
  { path: '/insights/bench-impact', label: 'Insights', icon: Activity }
];

export const adminRoutes: RouteItem[] = [
  { path: '/admin', label: 'Operations', end: true, icon: Home },
  { path: '/admin/data-operations', label: 'Data Ops', icon: Database },
  { path: '/admin/ingestion/tasks', label: 'Ingestion', icon: CloudUpload },
  { path: '/admin/reviews', label: 'Reviews', icon: FileSearch },
  { path: '/admin/conflicts', label: 'Conflicts', icon: AlertTriangle },
  { path: '/admin/entities', label: 'Entities', icon: Layers },
  { path: '/admin/evidence', label: 'Evidence', icon: ShieldCheck },
  { path: '/admin/sources', label: 'Sources', icon: Globe2 },
  { path: '/admin/rules', label: 'Rules', icon: ListChecks },
  { path: '/admin/publication', label: 'Publication', icon: Send },
  { path: '/admin/monitoring', label: 'Monitoring', icon: Activity },
  { path: '/admin/workflows', label: 'Workflows', icon: ListChecks },
  { path: '/admin/audit', label: 'Audit', icon: Activity },
  { path: '/admin/users', label: 'Users', icon: Users },
  { path: '/admin/settings', label: 'Settings', icon: Settings }
];

export const publicPages: Record<string, PublicPageConfig> = {
  competition: {
    title: 'Competition Detail',
    eyebrow: 'Football',
    summary: 'World Cup 2026 competition hub with host cities, tournament stages, teams, evidence integrity, and key fixtures.',
    visual: 'competition',
    metrics: [
      { label: 'Total matches', value: '104', trend: '51 days', tone: 'info' },
      { label: 'Teams', value: '48', trend: 'qualified field', tone: 'success' },
      { label: 'Host cities', value: '16', trend: '3 nations', tone: 'neutral' }
    ],
    modules: [
      { title: 'Group standings', body: 'Dense tables for every group with points, goal difference, form, and qualification state.', meta: '48 teams' },
      { title: 'Knockout bracket', body: 'Stage-by-stage bracket rail from round of 32 to final with locked and projected matchups.', meta: '6 stages' },
      { title: 'Matchday timeline', body: 'Broadcast-style fixture sequence by date, venue, source status, and review confidence.', meta: '104 fixtures' }
    ]
  },
  team: {
    title: 'Team Detail',
    eyebrow: 'Verified team profile',
    summary: 'Team identity, tactical setup, squad depth, key players, upcoming matches, and data confidence in one stadium-grade view.',
    visual: 'team',
    metrics: [
      { label: 'Players', value: '26', trend: 'squad list', tone: 'info' },
      { label: 'Team chemistry', value: '89', trend: 'very high', tone: 'success' },
      { label: 'Data confidence', value: '94%', trend: 'verified', tone: 'success' }
    ],
    modules: [
      { title: 'Formation board', body: 'Pitch-based starting XI with ratings, role labels, and bench depth visible at a glance.', meta: '4-2-3-1' },
      { title: 'Squad list', body: 'Substitutes and roster cards grouped by position, fitness, and publication status.', meta: '26 players' },
      { title: 'Recent matches', body: 'Result strip with opponent, stage, kickoff, venue, and evidence links.', meta: '5 fixtures' }
    ]
  },
  player: {
    title: 'Player Detail',
    eyebrow: 'Player intelligence card',
    summary: 'A profile view for player identity, ratings, career history, evidence completeness, and public preview readiness.',
    visual: 'player',
    metrics: [
      { label: 'Overall', value: '91', trend: '+2 vs update', tone: 'success' },
      { label: 'Source complete', value: '92%', trend: '5 sources', tone: 'info' },
      { label: 'Status', value: 'Verified', trend: 'no conflicts', tone: 'success' }
    ],
    modules: [
      { title: 'Attribute radar', body: 'Radar and editable bars for pace, shooting, passing, dribbling, defending, and physical.', meta: '6 traits' },
      { title: 'Match log', body: 'Career and recent match rows with goals, assists, minutes, and source-backed status.', meta: '5 seasons' },
      { title: 'Evidence summary', body: 'Completeness ring with personal, career, attributes, media, and performance evidence.', meta: '92% complete' }
    ]
  },
  matches: {
    title: 'Match Schedule',
    eyebrow: 'Fixture explorer',
    summary: 'Schedule screen with stage filters, date rail, featured cards, venue context, and publication status.',
    visual: 'schedule',
    metrics: [
      { label: 'Today', value: '4', trend: 'fixture windows', tone: 'info' },
      { label: 'Venues', value: '16', trend: 'host cities', tone: 'neutral' },
      { label: 'Confirmed', value: '96%', trend: 'source checked', tone: 'success' }
    ],
    modules: [
      { title: 'Stage filters', body: 'Pill filters for group stage, round of 32, quarter finals, semi finals, and final.', meta: '6 stages' },
      { title: 'Date strip', body: 'Horizontal matchday strip built for quick scanning and time-zone aware browsing.', meta: 'Jun 11 - Jul 19' },
      { title: 'Match cards', body: 'Team crests, kickoff time, venue, group, source state, and detail entry point.', meta: '104 cards' }
    ]
  },
  matchDetail: {
    title: 'Match Detail',
    eyebrow: 'Fixture detail',
    summary: 'Live-ready match page for scoreline, lineups, event timeline, stats, officials, and evidence-backed match facts.',
    visual: 'match',
    metrics: [
      { label: 'Kickoff', value: '20:00', trend: 'venue local', tone: 'info' },
      { label: 'Lineups', value: 'Draft', trend: 'review pending', tone: 'warning' },
      { label: 'Stats feed', value: 'Ready', trend: 'adapter reserved', tone: 'success' }
    ],
    modules: [
      { title: 'Lineups', body: 'Home and away formations with starters, substitutes, captains, and unavailable players.', meta: '2 formations' },
      { title: 'Events', body: 'Timeline for goals, cards, substitutions, VAR checks, and source review status.', meta: 'minute rail' },
      { title: 'Stats', body: 'Possession, shots, expected goals, passes, fouls, and set-piece summary.', meta: '12 metrics' }
    ]
  },
  comparison: {
    title: 'Team Comparison',
    eyebrow: 'Head-to-head intelligence',
    summary: 'Side-by-side team comparison for identity, tactical matchup, squad depth, recent form, and performance deltas.',
    visual: 'comparison',
    metrics: [
      { label: 'Teams compared', value: '2', trend: 'query driven', tone: 'info' },
      { label: 'Signals', value: '18', trend: 'profile + match data', tone: 'success' },
      { label: 'Confidence', value: '91%', trend: 'verified inputs', tone: 'success' }
    ],
    modules: [
      { title: 'Team identity', body: 'Compare team badges, group context, ranking, staff, formation, and publication confidence.', meta: 'profile' },
      { title: 'Position matchup', body: 'Position-by-position PK blocks for attack, midfield, defense, goalkeeper, and bench depth.', meta: '11 roles' },
      { title: 'Performance delta', body: 'Difference bars for form, expected goals, pressing intensity, set pieces, and discipline.', meta: '18 signals' }
    ]
  },
  benchImpact: {
    title: 'Bench Impact',
    eyebrow: 'Substitution intelligence',
    summary: 'Bench contribution dashboard for substitute influence, timing windows, scenario planning, and tactical impact.',
    visual: 'bench',
    metrics: [
      { label: 'Bench goals', value: '17', trend: '+6 tournament avg', tone: 'success' },
      { label: 'Impact window', value: '61-75', trend: 'peak minutes', tone: 'info' },
      { label: 'Risk alerts', value: '4', trend: 'fatigue watch', tone: 'warning' }
    ],
    modules: [
      { title: 'Impact leaderboard', body: 'Rank substitutes by goals, assists, expected threat, defensive actions, and momentum swing.', meta: 'top 12' },
      { title: 'Substitution windows', body: 'Minute-band analysis showing when bench changes produce the highest verified impact.', meta: '5 windows' },
      { title: 'Scenario simulator', body: 'Static scenario shell for tactical substitutions before live lineup and event APIs are connected.', meta: '3 scenarios' }
    ]
  }
};

export const featuredMatches = [
  ['France', 'Australia', '21:00', 'Lusail Stadium', 'Group D'],
  ['Brazil', 'Serbia', '18:00', 'Al Bayt Stadium', 'Group C'],
  ['England', 'Iran', '15:00', 'Khalifa Stadium', 'Group B']
];

export const topTeams = ['Argentina', 'France', 'Brazil', 'England', 'Spain', 'Germany', 'Portugal', 'Netherlands'];

export const starPlayers = [
  ['K. Mbappe', 'France - FW', '91', '8.6'],
  ['E. Haaland', 'Norway - FW', '90', '8.4'],
  ['J. Bellingham', 'England - MF', '88', '8.2'],
  ['Vinicius Jr.', 'Brazil - FW', '87', '8.1']
];

export const adminPageConfigs: Record<string, AdminPageConfig> = {
  dataOperations: createAdminConfig('Data Operations', 'Data movement', 'Batch imports, exports, source snapshots, and rollback preparation before contracts are wired.', 'Open import wizard', 'Operation queue', [
    ['Competition seed import', 'Data team', 'Ready', 'success'],
    ['Roster export package', 'Ops lead', 'Draft', 'warning'],
    ['Venue snapshot sync', 'System', 'Queued', 'info']
  ], 'Operation package'),
  ingestionTasks: createAdminConfig('Ingestion Tasks', 'Source ingestion', 'Task templates for official feeds, trusted sites, retry strategy, and ownership handoff.', 'Create task', 'Task templates', [
    ['FIFA fixture pull', 'Scheduler', 'Enabled', 'success'],
    ['Squad source crawler', 'Ingestion', 'Paused', 'warning'],
    ['Venue metadata import', 'System', 'Queued', 'info']
  ], 'Task configuration'),
  ingestionRunLog: createAdminConfig('Ingestion Run Log', 'Run trace', 'Step-by-step run record with fetch, parse, diff, review, and publication handoff states.', 'Retry failed step', 'Run steps', [
    ['Fetch official fixtures', 'Worker 03', 'Complete', 'success'],
    ['Normalize kickoff times', 'Worker 03', 'Complete', 'success'],
    ['Diff roster entries', 'Worker 07', 'Needs review', 'warning']
  ], 'Selected run'),
  reviews: createAdminConfig('Review Queue', 'Fact review', 'Human review queue for new facts, changed values, source evidence, and approval decisions.', 'Assign reviewer', 'Pending facts', [
    ['Kylian Mbappe market value updated to EUR180.0M', 'You', 'High Priority', 'danger'],
    ['Brazil squad player list updated', 'Sarah K.', 'Minor Conflict', 'warning'],
    ['Match result France 2-1 England', 'Unassigned', 'Critical', 'danger'],
    ['Lusail Stadium capacity updated', 'David L.', 'No Conflicts', 'success'],
    ['Argentina starting XI confirmed', 'Maria G.', 'No Conflicts', 'success']
  ], 'Review decision'),
  reviewDetail: createAdminConfig('Fact Review Detail', 'Review detail', 'Side-by-side fact proposal, source evidence, reviewer notes, and decision history.', 'Approve fact', 'Evidence comparison', [
    ['Current published value', 'Official feed', 'Published', 'success'],
    ['Incoming candidate', 'Trusted source', 'Needs review', 'warning'],
    ['Reviewer note', 'Admin User', 'Open', 'info']
  ], 'Decision panel'),
  conflicts: createAdminConfig('Conflict Center', 'Conflict resolution', 'Conflicting facts grouped by entity, severity, affected surfaces, and source priority.', 'Resolve conflict', 'Conflict list', [
    ['Player birth date mismatch', 'Quality bot', 'High', 'danger'],
    ['Team abbreviation variant', 'Data team', 'Medium', 'warning'],
    ['Venue naming difference', 'Ops lead', 'Low', 'info']
  ], 'Resolution context'),
  entities: createAdminConfig('Entity Management', 'Master data', 'Entity search, merge candidates, aliases, external IDs, and canonical record status.', 'Merge records', 'Entity registry', [
    ['Argentina national team', 'Data steward', 'Canonical', 'success'],
    ['Hard Rock Stadium', 'Venue steward', 'Alias review', 'warning'],
    ['Player duplicate group', 'Quality bot', 'Open', 'danger']
  ], 'Entity profile'),
  competitionManagement: createAdminConfig('Competition Management', 'Competition editor', 'Competition structure editor for groups, rounds, standings rules, venues, and visibility state.', 'Edit structure', 'Competition sections', [
    ['Group stage rules', 'Tournament admin', 'Published', 'success'],
    ['Round of 32 shell', 'Tournament admin', 'Draft', 'warning'],
    ['Standing tiebreakers', 'Rules owner', 'Locked', 'neutral']
  ], 'Competition section'),
  teamEditor: createAdminConfig('Team Editor', 'Team data', 'Team profile editor for identity, squad links, staff, recent form, and public visibility.', 'Edit team', 'Team fields', [
    ['Public profile', 'Team steward', 'Published', 'success'],
    ['Squad relationship map', 'Data team', 'Draft', 'warning'],
    ['External IDs', 'System', 'Synced', 'success']
  ], 'Team record'),
  playerEditor: createAdminConfig('Player Editor', 'Player data', 'Player identity, attributes, affiliations, match logs, and evidence-backed fact controls.', 'Edit player', 'Player fields', [
    ['Identity profile', 'Player steward', 'Published', 'success'],
    ['Attribute set', 'Analyst', 'Draft', 'warning'],
    ['Availability status', 'Medical feed', 'Open', 'info']
  ], 'Player record'),
  matchEditor: createAdminConfig('Match Editor', 'Match operations', 'Fixture editor for kickoff, teams, lineups, officials, events, stats, and publication state.', 'Edit match', 'Match fields', [
    ['Fixture header', 'Scheduler', 'Published', 'success'],
    ['Lineup package', 'Match ops', 'Draft', 'warning'],
    ['Stats adapter state', 'System', 'Ready', 'info']
  ], 'Match record'),
  evidence: createAdminConfig('Evidence Library', 'Evidence control', 'Evidence source browser for URLs, documents, snapshots, citations, trust level, and review usage.', 'Add evidence', 'Evidence records', [
    ['Official fixture bulletin', 'Source admin', 'Trusted', 'success'],
    ['Roster announcement page', 'Review team', 'Needs review', 'warning'],
    ['Archived venue sheet', 'System', 'Stored', 'info']
  ], 'Evidence record'),
  sources: createAdminConfig('Source Management', 'Source governance', 'Source catalog with trust tier, adapter coverage, robots policy notes, and ownership.', 'Add source', 'Source catalog', [
    ['FIFA official API', 'Platform', 'Trusted', 'success'],
    ['Transfermarkt profile pages', 'Data team', 'Monitored', 'info'],
    ['Local venue feed', 'Ops lead', 'Review', 'warning']
  ], 'Source policy'),
  rules: createAdminConfig('Rules Management', 'Quality rules', 'Validation rules, review thresholds, conflict scoring, source priority, and publish gates.', 'Create rule', 'Rule set', [
    ['Official source override', 'Quality owner', 'Enabled', 'success'],
    ['Kickoff time drift alert', 'Scheduler', 'Enabled', 'success'],
    ['Duplicate player detector', 'Data team', 'Tuning', 'warning']
  ], 'Rule configuration'),
  publication: createAdminConfig('Publication Management', 'Publish control', 'Preview, approve, publish, rollback, and audit published data packages across public surfaces.', 'Open preview', 'Publish packages', [
    ['Daily fixture update', 'Publisher', 'Ready', 'success'],
    ['Squad profile refresh', 'Review team', 'Blocked', 'danger'],
    ['Evidence citation patch', 'Ops lead', 'Draft', 'warning']
  ], 'Publish gate'),
  monitoring: createAdminConfig('Monitoring & Reports', 'Platform monitoring', 'Operational monitoring for ingestion services, API readiness, reporting exports, and alert ownership.', 'Export report', 'Monitoring checks', [
    ['Public API health check', 'Platform', 'Healthy', 'success'],
    ['Ingestion latency report', 'Ops lead', 'Watch', 'warning'],
    ['Evidence export package', 'Publisher', 'Ready', 'success']
  ], 'Report package'),
  workflows: createAdminConfig('Workflow Automation', 'Automation control', 'Automation canvas for review routing, publish gates, ingestion retries, notifications, and run history.', 'Create workflow', 'Automation rules', [
    ['High severity conflict route', 'Quality owner', 'Enabled', 'success'],
    ['Nightly fixture report', 'Scheduler', 'Draft', 'warning'],
    ['Failed adapter retry', 'Platform', 'Enabled', 'success']
  ], 'Workflow detail'),
  audit: createAdminConfig('Audit Log', 'Audit trail', 'Immutable activity stream for login, data edits, reviews, publications, and permission changes.', 'Export audit', 'Audit events', [
    ['Review approved', 'Admin User', 'Recorded', 'success'],
    ['Publication rollback opened', 'Publisher', 'Open', 'warning'],
    ['Permission changed', 'Security admin', 'Recorded', 'info']
  ], 'Audit event'),
  users: createAdminConfig('Users & Permissions', 'Access control', 'Admin users, roles, permissions, reviewer assignment groups, and security status.', 'Invite user', 'User directory', [
    ['Admin User', 'Security admin', 'Active', 'success'],
    ['Review Lead', 'Security admin', 'Active', 'success'],
    ['Source Contractor', 'Ops lead', 'Limited', 'warning']
  ], 'Permission set'),
  settings: createAdminConfig('System Settings', 'System controls', 'Environment settings, feature flags, cache policy, publication windows, and notification defaults.', 'Save settings', 'Setting groups', [
    ['Public cache policy', 'Platform', 'Enabled', 'success'],
    ['Review SLA alerts', 'Ops lead', 'Draft', 'warning'],
    ['Feature flags', 'Platform', 'Ready', 'info']
  ], 'Setting group')
};

function createAdminConfig(
  title: string,
  eyebrow: string,
  description: string,
  primaryAction: string,
  tableTitle: string,
  rows: Array<[string, string, string, StatusTone]>,
  detailTitle: string
): AdminPageConfig {
  return {
    title,
    eyebrow,
    description,
    primaryAction,
    tableTitle,
    rows: rows.map(([item, owner, status, tone], index) => ({
      id: `${title}-${index}`,
      item,
      owner,
      status,
      tone
    })),
    detailTitle,
    detailItems: [
      'Typed API integration pending',
      'Filters, sorting, pagination, and batch selection use shared table controls',
      'Empty, loading, and error states reuse shared UI components'
    ],
    metrics: [
      { label: 'Open items', value: String(rows.length), trend: 'static planning data', tone: 'info' },
      { label: 'Review SLA', value: '92%', trend: 'target coverage', tone: 'success' },
      { label: 'Blocked', value: String(rows.filter((row) => row[3] === 'danger').length), trend: 'needs owner', tone: rows.some((row) => row[3] === 'danger') ? 'danger' : 'neutral' }
    ]
  };
}
