import {
  type PageResult,
  type PublicMatch,
  type PublicSearchEntityType,
  type PublicSearchResponse,
  type PublicTeam,
  type PublicTeamBundle,
  type PublicTeamScheduleMatch,
  type PublicTeamSquad,
  type PublicTeamSquadPlayer
} from '../api/public';
import { type AdminPageConfig, type AdminRow, type MetricTone, type StatusTone } from '../data/platformContent';

type PublicSearchQuery = {
  q: string;
  types?: PublicSearchEntityType[];
};

type PublicMatchQuery = {
  competitionId?: number;
  page?: number;
  pageSize?: number;
  status?: string;
  teamId?: number;
};

type MockMetric = {
  label: string;
  tone: MetricTone;
  trend: string;
  value: string;
};

export type MockHomeFeaturedMatch = {
  away: string;
  group: string;
  home: string;
  id: number;
  label: string;
  status: string;
  time: string;
  tone: StatusTone;
  venue: string;
};

export type MockTeamComparison = {
  sourceLabel: string;
  leftTeam: string;
  rightTeam: string;
  winnerDelta: string;
  insight: string;
  metrics: Array<{
    label: string;
    left: string;
    right: string;
    edge: string;
  }>;
};

export type MockBenchImpact = {
  sourceLabel: string;
  summary: string;
  players: Array<{
    id: number;
    name: string;
    role: string;
    score: string;
  }>;
  windows: Array<{
    label: string;
    value: number;
  }>;
};

export type MockCompetitionSummary = {
  sourceLabel: string;
  title: string;
  stats: Array<{
    label: string;
    value: string;
  }>;
  timeline: string[];
};

export type MockPlayerProfile = {
  sourceLabel: string;
  name: string;
  team: string;
  role: string;
  rating: string;
  evidenceScore: string;
  attributes: Array<{
    label: string;
    value: number;
  }>;
};

export type MockAdminWorkspace = {
  detailItems: string[];
  metrics: MockMetric[];
  rows: AdminRow[];
  sourceLabel: string;
  updatedAt: string;
};

export type MockIngestionHealth = {
  avgLatency: string;
  label: string;
  sla: string;
  successRate: string;
  totalEvents: string;
};

export type MockConflictAlert = {
  item: string;
  status: string;
  tone: StatusTone;
};

export type MockTopSource = {
  facts: string;
  name: string;
  trust: string;
};

export type MockAdminDashboardSnapshot = {
  conflictAlerts: MockConflictAlert[];
  ingestionHealth: MockIngestionHealth;
  metrics: MockMetric[];
  reviewRows: AdminRow[];
  sourceLabel: string;
  topSources: MockTopSource[];
  updatedAt: string;
};

export type MockReviewEvidenceItem = {
  score: string;
  source: string;
  tone: StatusTone;
};

export type MockReviewConflictItem = {
  label: string;
  status: 'supporting' | 'contradicting';
  value: string;
};

export type MockReviewQueueSnapshot = {
  confidenceLabel: string;
  conflictItems: MockReviewConflictItem[];
  detailMeta: Array<{
    label: string;
    value: string;
  }>;
  detailTitle: string;
  evidenceItems: MockReviewEvidenceItem[];
  rows: AdminRow[];
  sourceLabel: string;
  updatedAt: string;
};

const mockTeams: Record<number, PublicTeam> = {
  10: {
    id: 10,
    competitionId: 1,
    name: 'Argentina',
    country: 'Argentina',
    coachName: 'Lionel Scaloni',
    formation: '4-3-3',
    publishStatus: 'PUBLISHED'
  },
  11: {
    id: 11,
    competitionId: 1,
    name: 'France',
    country: 'France',
    coachName: 'Didier Deschamps',
    formation: '4-2-3-1',
    publishStatus: 'PUBLISHED'
  }
};

const argentinaStarters: PublicTeamSquadPlayer[] = [
  ['Emiliano Martinez', 'GK', 23, 88],
  ['Nahuel Molina', 'RB', 26, 82],
  ['Cristian Romero', 'CB', 13, 86],
  ['Nicolas Otamendi', 'CB', 19, 83],
  ['Nicolas Tagliafico', 'LB', 3, 81],
  ['Rodrigo De Paul', 'CM', 7, 84],
  ['Enzo Fernandez', 'CM', 24, 86],
  ['Alexis Mac Allister', 'CM', 20, 85],
  ['Lionel Messi', 'RW', 10, 91],
  ['Julian Alvarez', 'ST', 9, 87],
  ['Angel Di Maria', 'LW', 11, 84]
].map(([name, position, shirtNumber, profileScore], index) => ({
  name: String(name),
  playerId: 100 + index,
  position: String(position),
  profileScore: Number(profileScore),
  shirtNumber: Number(shirtNumber)
}));

const mockSquads: Record<number, PublicTeamSquad> = {
  10: {
    teamId: 10,
    formation: '4-3-3',
    starters: argentinaStarters,
    substitutes: [
      { playerId: 121, name: 'Lautaro Martinez', position: 'ST', shirtNumber: 22, profileScore: 86 },
      { playerId: 122, name: 'Leandro Paredes', position: 'DM', shirtNumber: 5, profileScore: 82 },
      { playerId: 123, name: 'Paulo Dybala', position: 'AM', shirtNumber: 21, profileScore: 84 }
    ]
  },
  11: {
    teamId: 11,
    formation: '4-2-3-1',
    starters: [],
    substitutes: []
  }
};

const mockMatches: PublicMatch[] = [
  {
    id: 1000,
    competitionId: 1,
    homeTeamId: 10,
    awayTeamId: 11,
    homeTeamName: 'Argentina',
    awayTeamName: 'France',
    matchTime: '2026-06-13T20:00:00',
    venue: 'MetLife Stadium',
    stageName: 'Group A',
    status: 'SCHEDULED',
    score: null,
    keyEvents: []
  },
  {
    id: 1001,
    competitionId: 1,
    homeTeamId: 20,
    awayTeamId: 21,
    homeTeamName: 'Canada',
    awayTeamName: 'Mexico',
    matchTime: '2026-06-11T21:00:00',
    venue: 'MetLife Stadium',
    stageName: 'Opening Match',
    status: 'SCHEDULED',
    score: null,
    keyEvents: []
  },
  {
    id: 1002,
    competitionId: 1,
    homeTeamId: 30,
    awayTeamId: 31,
    homeTeamName: 'Brazil',
    awayTeamName: 'Serbia',
    matchTime: '2026-06-14T18:00:00',
    venue: 'AT&T Stadium',
    stageName: 'Group C',
    status: 'PREVIEW',
    score: null,
    keyEvents: []
  }
];

const mockTeamSchedule: Record<number, PublicTeamScheduleMatch[]> = {
  10: [
    {
      matchId: 1000,
      competitionId: 1,
      opponentTeamId: 11,
      opponentName: 'France',
      homeAway: 'HOME',
      matchTime: '2026-06-13T20:00:00',
      stageName: 'Group A',
      status: 'SCHEDULED'
    },
    {
      matchId: 1003,
      competitionId: 1,
      opponentTeamId: 30,
      opponentName: 'Brazil',
      homeAway: 'AWAY',
      matchTime: '2026-06-18T18:00:00',
      stageName: 'Group A',
      status: 'SCHEDULED'
    }
  ]
};

export const mockPublicHomeSnapshot = {
  sourceLabel: 'Mock API Snapshot',
  freshness: 'Data freshness 42s',
  heroMetrics: [
    { label: 'Data points / match', value: '28,914' },
    { label: 'Verified sources', value: '100%' },
    { label: 'Teams analyzed', value: '186' }
  ],
  featuredMatches: [
    {
      away: 'Mexico',
      group: 'Opening Match',
      home: 'Canada',
      id: 1001,
      label: 'Canada vs Mexico',
      status: 'Upcoming',
      time: '21:00',
      tone: 'warning',
      venue: 'MetLife Stadium'
    },
    {
      away: 'France',
      group: 'Group A - Matchday 1',
      home: 'Argentina',
      id: 1000,
      label: 'Argentina vs France',
      status: 'Preview',
      time: '20:00',
      tone: 'info',
      venue: 'MetLife Stadium'
    },
    {
      away: 'Serbia',
      group: 'Group C - Matchday 1',
      home: 'Brazil',
      id: 1002,
      label: 'Brazil vs Serbia',
      status: 'Published',
      time: '18:00',
      tone: 'success',
      venue: 'AT&T Stadium'
    }
  ] satisfies MockHomeFeaturedMatch[],
  topTeams: [
    { name: 'Argentina', points: 1842 },
    { name: 'France', points: 1813 },
    { name: 'Brazil', points: 1784 },
    { name: 'England', points: 1755 },
    { name: 'Spain', points: 1726 },
    { name: 'Germany', points: 1697 },
    { name: 'Portugal', points: 1668 },
    { name: 'Netherlands', points: 1639 }
  ],
  starPlayers: [
    { form: '8.6', name: 'K. Mbappe', rating: '91', role: 'France - FW' },
    { form: '8.4', name: 'L. Messi', rating: '91', role: 'Argentina - RW' },
    { form: '8.2', name: 'J. Bellingham', rating: '88', role: 'England - MF' },
    { form: '8.1', name: 'Vinicius Jr.', rating: '87', role: 'Brazil - FW' }
  ],
  insights: [
    { label: 'Power Rankings Update', tone: 'warning' as StatusTone },
    { label: 'France bench edge after 70m', tone: 'success' as StatusTone },
    { label: 'Set-piece threat rising in Group C', tone: 'success' as StatusTone }
  ]
};

const searchIndex = [
  { type: 'team', id: 10, title: 'Argentina', subtitle: 'Team - 4-3-3 verified', targetUrl: '/teams/10' },
  { type: 'team', id: 11, title: 'France', subtitle: 'Team - bench depth leader', targetUrl: '/teams/11' },
  { type: 'player', id: 100, title: 'Lionel Messi', subtitle: 'Player - Argentina RW', targetUrl: '/players/100' },
  { type: 'match', id: 1000, title: 'Argentina vs France', subtitle: 'Group A - MetLife Stadium', targetUrl: '/matches/1000' },
  { type: 'competition', id: 1, title: 'World Cup 2026', subtitle: 'Competition - 48 teams', targetUrl: '/competitions/1' }
];

function pageResult<T>(list: T[], page = 1, pageSize = 20): PageResult<T> {
  const start = (page - 1) * pageSize;
  return {
    page,
    pageSize,
    total: list.length,
    list: list.slice(start, start + pageSize)
  };
}

function findTeam(teamId: number) {
  return mockTeams[teamId] ?? mockTeams[10];
}

function findSquad(teamId: number) {
  return mockSquads[teamId] ?? mockSquads[10];
}

export const mockTeamComparison: MockTeamComparison = {
  sourceLabel: 'Mock comparison API',
  leftTeam: 'Argentina',
  rightTeam: 'France',
  winnerDelta: 'Argentina +3.7',
  insight: 'France bench edge after 70m',
  metrics: [
    { edge: 'ARG +4', label: 'Press resistance', left: '91', right: '87' },
    { edge: 'FRA +5', label: 'Bench depth', left: '78', right: '83' },
    { edge: 'ARG +3', label: 'Chance quality', left: '2.18 xG', right: '2.04 xG' }
  ]
};

export const mockBenchImpact: MockBenchImpact = {
  sourceLabel: 'Mock bench API',
  summary: 'Substitutes created +2.4 expected threat across the last three matches.',
  players: [
    { id: 121, name: 'Lautaro Martinez', role: 'Goal threat', score: '+1.8 xT' },
    { id: 122, name: 'Olivier Giroud', role: 'Aerial target', score: '+1.4 xT' },
    { id: 123, name: 'Giovanni Reyna', role: 'Chance creation', score: '+1.1 xT' }
  ],
  windows: [
    { label: '46-60', value: 44 },
    { label: '61-75', value: 86 },
    { label: '76-90', value: 52 }
  ]
};

export const mockCompetitionSummary: MockCompetitionSummary = {
  sourceLabel: 'Mock competition API',
  title: 'World Cup 2026',
  stats: [
    { label: 'qualified teams', value: '48' },
    { label: 'host cities', value: '16' },
    { label: 'scheduled matches', value: '104' }
  ],
  timeline: ['Group draw locked', 'Venue allocation verified', 'Opening match package ready']
};

export const mockPlayerProfile: MockPlayerProfile = {
  sourceLabel: 'Mock player API',
  name: 'Lionel Messi',
  team: 'Argentina',
  role: 'RW / Playmaker',
  rating: '91',
  evidenceScore: '94%',
  attributes: [
    { label: 'Passing', value: 94 },
    { label: 'Vision', value: 96 },
    { label: 'Chance creation', value: 92 }
  ]
};

export const mockPublicApi = {
  async search(query: PublicSearchQuery): Promise<PublicSearchResponse> {
    const keyword = query.q.trim().toLocaleLowerCase();
    const allowedTypes = new Set(query.types);
    return {
      list: searchIndex.filter((item) => {
        const typeMatches = allowedTypes.size === 0 || allowedTypes.has(item.type as PublicSearchEntityType);
        const keywordMatches = [item.title, item.subtitle].join(' ').toLocaleLowerCase().includes(keyword);
        return typeMatches && keywordMatches;
      })
    };
  },
  async listMatches(query: PublicMatchQuery = {}): Promise<PageResult<PublicMatch>> {
    const filtered = mockMatches.filter((match) => {
      const competitionMatches = !query.competitionId || match.competitionId === query.competitionId;
      const statusMatches = !query.status || match.status === query.status;
      const teamMatches = !query.teamId || match.homeTeamId === query.teamId || match.awayTeamId === query.teamId;
      return competitionMatches && statusMatches && teamMatches;
    });
    return pageResult(filtered, query.page, query.pageSize);
  },
  async getMatch(matchId: number): Promise<PublicMatch> {
    return mockMatches.find((match) => match.id === matchId) ?? mockMatches[0];
  },
  async getTeam(teamId: number): Promise<PublicTeam> {
    return findTeam(teamId);
  },
  async getTeamSquad(teamId: number): Promise<PublicTeamSquad> {
    return findSquad(teamId);
  },
  async listTeamSchedule(teamId: number, query: Pick<PublicMatchQuery, 'page' | 'pageSize'> = {}): Promise<PageResult<PublicTeamScheduleMatch>> {
    return pageResult(mockTeamSchedule[teamId] ?? mockTeamSchedule[10], query.page, query.pageSize);
  },
  async getTeamBundle(teamId: number): Promise<PublicTeamBundle> {
    const team = await this.getTeam(teamId);
    const squad = await this.getTeamSquad(teamId);
    const schedule = await this.listTeamSchedule(teamId);
    return { schedule, squad, team };
  },
  async getTeamComparison(_teamA?: number, _teamB?: number): Promise<MockTeamComparison> {
    return mockTeamComparison;
  },
  async getBenchImpact(): Promise<MockBenchImpact> {
    return mockBenchImpact;
  },
  async getCompetitionSummary(_competitionId?: number): Promise<MockCompetitionSummary> {
    return mockCompetitionSummary;
  },
  async getPlayerProfile(_playerId?: number): Promise<MockPlayerProfile> {
    return mockPlayerProfile;
  }
};

const adminRowsByTitle: Record<string, AdminRow[]> = {
  'Data Operations': [
    { id: 'mock-data-ops-1', item: 'Source adapter sync backlog', owner: 'Data platform', status: 'Watch', tone: 'warning' },
    { id: 'mock-data-ops-2', item: 'Venue snapshot package', owner: 'Ops lead', status: 'Ready', tone: 'success' },
    { id: 'mock-data-ops-3', item: 'Roster export verification', owner: 'Review lead', status: 'Queued', tone: 'info' }
  ],
  'Monitoring & Reports': [
    { id: 'mock-monitoring-1', item: 'API latency spike at /api/public/matches', owner: 'Platform', status: 'Watch', tone: 'warning' },
    { id: 'mock-monitoring-2', item: 'Daily data quality PDF', owner: 'Publisher', status: 'Ready', tone: 'success' },
    { id: 'mock-monitoring-3', item: 'Source freshness CSV', owner: 'Auditor', status: 'Queued', tone: 'info' }
  ],
  'Workflow Automation': [
    { id: 'mock-workflow-1', item: 'Conflict severity auto-route', owner: 'Quality owner', status: 'Enabled', tone: 'success' },
    { id: 'mock-workflow-2', item: 'Nightly fixture report draft', owner: 'Scheduler', status: 'Draft', tone: 'warning' },
    { id: 'mock-workflow-3', item: 'Failed adapter retry policy', owner: 'Platform', status: 'Enabled', tone: 'success' }
  ],
  'Evidence Library': [
    { id: 'mock-evidence-1', item: 'Official lineup PDF requires citation', owner: 'Evidence steward', status: 'Needs citation', tone: 'warning' },
    { id: 'mock-evidence-2', item: 'Venue capacity archive linked to source chain', owner: 'Source admin', status: 'Stored', tone: 'success' },
    { id: 'mock-evidence-3', item: 'Opening match media package awaiting checksum', owner: 'Review team', status: 'Queued', tone: 'info' }
  ],
  'Source Management': [
    { id: 'mock-source-1', item: 'FIFA official feed freshness audit', owner: 'Platform', status: 'Trusted', tone: 'success' },
    { id: 'mock-source-2', item: 'Transfermarkt profile adapter coverage', owner: 'Data team', status: 'Monitored', tone: 'info' },
    { id: 'mock-source-3', item: 'Regional venue feed ownership review', owner: 'Ops lead', status: 'Review', tone: 'warning' }
  ],
  'Rules Management': [
    { id: 'mock-rule-1', item: 'Auto-approve threshold calibration', owner: 'Quality owner', status: 'Tuning', tone: 'warning' },
    { id: 'mock-rule-2', item: 'Official source priority gate', owner: 'Rules owner', status: 'Enabled', tone: 'success' },
    { id: 'mock-rule-3', item: 'Kickoff time drift detector', owner: 'Scheduler', status: 'Enabled', tone: 'success' }
  ]
};

export const mockAdminDashboardSnapshot: MockAdminDashboardSnapshot = {
  sourceLabel: 'Mock dashboard API',
  updatedAt: 'Updated 42 sec ago',
  metrics: [
    { label: 'Facts Processed', value: '486,214', trend: '+18.2% vs last 7 days', tone: 'info' },
    { label: 'Verified Facts', value: '98.6%', trend: '+2.1pp vs last 7 days', tone: 'success' },
    { label: 'Conflicts Detected', value: '237', trend: '+12.7% vs last 7 days', tone: 'warning' },
    { label: 'Pending Review', value: '24', trend: '+8 vs last 7 days', tone: 'danger' },
    { label: 'Published Today', value: '1,562', trend: '+24.5% vs yesterday', tone: 'info' }
  ],
  reviewRows: [
    { id: 'mock-dashboard-review-1', item: 'Projection integrity drift', owner: 'Quality lead', status: 'High Priority', tone: 'danger' },
    { id: 'mock-dashboard-review-2', item: 'Roster export verification', owner: 'Review lead', status: 'Queued', tone: 'info' },
    { id: 'mock-dashboard-review-3', item: 'Source adapter sync backlog', owner: 'Data platform', status: 'Watch', tone: 'warning' },
    { id: 'mock-dashboard-review-4', item: 'Venue snapshot package', owner: 'Ops lead', status: 'Ready', tone: 'success' },
    { id: 'mock-dashboard-review-5', item: 'Evidence citation patch', owner: 'Publisher', status: 'Draft', tone: 'warning' }
  ],
  ingestionHealth: {
    avgLatency: '148ms',
    label: 'Success Rate',
    sla: 'Freshness SLA 97%',
    successRate: '98.7%',
    totalEvents: '13,011'
  },
  conflictAlerts: [
    { item: 'Projection integrity drift', status: 'High', tone: 'danger' },
    { item: 'Match event timestamp conflict', status: 'Medium', tone: 'warning' },
    { item: 'Team lineup player mismatch', status: 'Medium', tone: 'warning' }
  ],
  topSources: [
    { facts: '5,842', name: 'FIFA Official', trust: '99.2%' },
    { facts: '4,921', name: 'Transfermarkt', trust: '98.0%' },
    { facts: '4,000', name: 'ESPN', trust: '96.8%' },
    { facts: '3,079', name: 'Sports Daily', trust: '95.6%' }
  ]
};

export const mockReviewQueueSnapshot: MockReviewQueueSnapshot = {
  sourceLabel: 'Mock review API',
  updatedAt: 'Updated 42 sec ago',
  confidenceLabel: 'Reviewer confidence 91%',
  detailTitle: 'Evidence diff requires second source',
  detailMeta: [
    { label: 'Entity', value: 'Kylian Mbappe' },
    { label: 'Fact Type', value: 'Market Value' },
    { label: 'Observed On', value: 'May 18, 2026' }
  ],
  rows: [
    { id: 'mock-review-1', item: 'Evidence diff requires second source', owner: 'You', status: 'High Priority', tone: 'danger' },
    { id: 'mock-review-2', item: 'Brazil squad player list updated', owner: 'Sarah K.', status: 'Minor Conflict', tone: 'warning' },
    { id: 'mock-review-3', item: 'Match result France 2-1 England', owner: 'Unassigned', status: 'Critical', tone: 'danger' },
    { id: 'mock-review-4', item: 'Lusail Stadium capacity updated', owner: 'David L.', status: 'No Conflicts', tone: 'success' },
    { id: 'mock-review-5', item: 'Argentina starting XI confirmed', owner: 'Maria G.', status: 'No Conflicts', tone: 'success' }
  ],
  evidenceItems: [
    { source: 'Transfermarkt', score: '98/100', tone: 'success' },
    { source: 'FIFA Official', score: '96/100', tone: 'success' },
    { source: "L'Equipe", score: '74/100', tone: 'warning' }
  ],
  conflictItems: [
    { label: 'Supporting', status: 'supporting', value: '94/100' },
    { label: 'Contradicting', status: 'contradicting', value: '35/100' }
  ]
};

export function getMockReviewQueueSnapshot(config: AdminPageConfig): MockReviewQueueSnapshot {
  return {
    ...mockReviewQueueSnapshot,
    rows: adminRowsByTitle[config.title] ?? mockReviewQueueSnapshot.rows
  };
}

export function getMockAdminWorkspace(config: AdminPageConfig): MockAdminWorkspace {
  const rows = adminRowsByTitle[config.title] ?? config.rows;
  return {
    detailItems: [
      `Mock payload mapped for ${config.title}`,
      'Ready to replace with typed API response during integration',
      ...config.detailItems.slice(1)
    ],
    metrics: config.metrics,
    rows,
    sourceLabel: 'Mock API response',
    updatedAt: 'Updated 42 sec ago'
  };
}
