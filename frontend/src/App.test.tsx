import { cleanup, render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, vi } from 'vitest';
import { App } from './App';
import { useSessionStore } from './stores/sessionStore';

function renderAt(path: string) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <App />
    </MemoryRouter>
  );
}

const adminSession = {
  accessToken: 'token-1',
  tokenType: 'Bearer',
  expiresAt: '2026-06-15T12:00:00',
  user: {
    id: 1,
    username: 'admin',
    displayName: 'Admin User',
    roles: ['SUPER_ADMIN'],
    permissions: ['review:read']
  }
};

const publicPages = [
  {
    path: '/competitions/1',
    heading: 'Competition Detail',
    modules: ['Group standings', 'Knockout bracket', 'Matchday timeline'],
    testId: 'competition-detail-surface',
    designSections: ['Host cities map', 'Published evidence']
  },
  {
    path: '/teams/10',
    heading: 'Team Detail',
    modules: ['Formation board', 'Squad list', 'Recent matches'],
    testId: 'team-detail-surface',
    designSections: ['Starting XI', 'Performance radar']
  },
  {
    path: '/players/100',
    heading: 'Player Detail',
    modules: ['Attribute radar', 'Match log', 'Evidence summary'],
    testId: 'player-profile-surface',
    designSections: ['Career Timeline', 'Evidence completeness']
  },
  {
    path: '/matches',
    heading: 'Match Schedule',
    modules: ['Stage filters', 'Date strip', 'Match cards'],
    testId: 'match-schedule-surface',
    designSections: ['Schedule controls', 'Venue matrix']
  },
  {
    path: '/matches/1000',
    heading: 'Match Detail',
    modules: ['Lineups', 'Events', 'Stats'],
    testId: 'match-detail-surface',
    designSections: ['Match scoreboard', 'Evidence ledger']
  },
  {
    path: '/compare?teamA=10&teamB=11',
    heading: 'Team Comparison',
    modules: ['Team identity', 'Position matchup', 'Performance delta'],
    testId: 'team-comparison-surface',
    designSections: ['Comparison matrix', 'Position PK']
  },
  {
    path: '/insights/bench-impact',
    heading: 'Bench Impact',
    modules: ['Impact leaderboard', 'Substitution windows', 'Scenario simulator'],
    testId: 'bench-impact-surface',
    designSections: ['Bench influence chart', 'Substitution scenarios']
  }
];

const adminPages = [
  { path: '/admin/data-operations', heading: 'Data Operations', surface: 'admin-data-operations-surface', sections: ['Pipeline stages', 'Source health'] },
  { path: '/admin/ingestion/tasks', heading: 'Ingestion Tasks', surface: 'admin-ingestion-tasks-surface', sections: ['Task filters', 'Queue health'] },
  { path: '/admin/ingestion/runs/1', heading: 'Ingestion Run Log', surface: 'admin-ingestion-run-log-surface', sections: ['Run timeline', 'Log console'] },
  { path: '/admin/reviews', heading: 'Review Queue', surface: 'admin-review-queue-surface', sections: ['Evidence Summary', 'Conflict Check'] },
  { path: '/admin/reviews/1', heading: 'Fact Review Detail', surface: 'admin-fact-review-detail-surface', sections: ['Evidence chain', 'Decision panel'] },
  { path: '/admin/conflicts', heading: 'Conflict Center', surface: 'admin-conflict-center-surface', sections: ['Candidate values', 'Impact analysis'] },
  { path: '/admin/entities', heading: 'Entity Management', surface: 'admin-entity-management-surface', sections: ['Entity type filters', 'Relationship graph'] },
  { path: '/admin/competitions/1', heading: 'Competition Management', surface: 'admin-competition-management-surface', sections: ['Group A-H matrix', 'Knockout preview'] },
  { path: '/admin/teams/10', heading: 'Team Editor', surface: 'admin-team-editor-surface', sections: ['Formation editor', 'Roster drawer'] },
  { path: '/admin/players/100', heading: 'Player Editor', surface: 'admin-player-editor-surface', sections: ['Attribute editor', 'Career records'] },
  { path: '/admin/matches/1000', heading: 'Match Editor', surface: 'admin-match-editor-surface', sections: ['Lineup builder', 'Event timeline editor'] },
  { path: '/admin/evidence', heading: 'Evidence Library', surface: 'admin-evidence-library-surface', sections: ['Evidence search', 'Source types'] },
  { path: '/admin/sources', heading: 'Source Management', surface: 'admin-source-management-surface', sections: ['Source reliability', 'Adapter coverage'] },
  { path: '/admin/rules', heading: 'Rules Management', surface: 'admin-rules-management-surface', sections: ['Rule thresholds', 'Conflict weights'] },
  { path: '/admin/publication', heading: 'Publication Management', surface: 'admin-publication-management-surface', sections: ['Publication candidates', 'Rollback plan'] },
  { path: '/admin/audit', heading: 'Audit Log', surface: 'admin-audit-log-surface', sections: ['Audit filters', 'Field diff'] },
  { path: '/admin/users', heading: 'Users & Permissions', surface: 'admin-users-permissions-surface', sections: ['Role matrix', 'MFA status'] },
  { path: '/admin/settings', heading: 'System Settings', surface: 'admin-system-settings-surface', sections: ['Feature flags', 'Danger zone'] },
  { path: '/admin/monitoring', heading: 'Monitoring & Reports', surface: 'admin-monitoring-reports-surface', sections: ['Service health', 'Report exports'] },
  { path: '/admin/workflows', heading: 'Workflow Automation', surface: 'admin-workflow-automation-surface', sections: ['Workflow canvas', 'Automation runs'] }
];

const adminExperiencePages = [
  { path: '/admin/data-operations', markers: ['Pipeline command board', 'Retry recommendation'] },
  { path: '/admin/ingestion/tasks', markers: ['Task scheduler board', 'Dead letter watch'] },
  { path: '/admin/ingestion/runs/1', markers: ['Live log console', 'WARN schema drift'] },
  { path: '/admin/reviews/1', markers: ['Fact evidence decision', 'Approve with audit note'] },
  { path: '/admin/conflicts', markers: ['Source arbitration board', 'Recommended canonical value'] },
  { path: '/admin/entities', markers: ['Entity relationship graph', 'Merge candidate queue'] },
  { path: '/admin/competitions/1', markers: ['Tournament structure editor', 'Host venue allocation'] },
  { path: '/admin/teams/10', markers: ['Formation canvas', 'Bench & evidence drawer'] },
  { path: '/admin/players/100', markers: ['Attribute sliders', 'Poster crop preview'] },
  { path: '/admin/matches/1000', markers: ['Event timeline builder', 'Lineup validation'] },
  { path: '/admin/evidence', markers: ['Evidence browser', 'Structured extraction preview'] },
  { path: '/admin/sources', markers: ['Source reliability matrix', 'Adapter coverage grid'] },
  { path: '/admin/rules', markers: ['Rule condition builder', 'Impact simulation'] },
  { path: '/admin/publication', markers: ['Release candidate board', 'Rollback rehearsal'] },
  { path: '/admin/audit', markers: ['Audit diff inspector', 'Trace chain'] },
  { path: '/admin/users', markers: ['Permission matrix', 'MFA enforcement'] },
  { path: '/admin/settings', markers: ['Environment controls', 'Danger confirmation zone'] },
  { path: '/admin/monitoring', markers: ['SLA trend wall', 'Report export center'] },
  { path: '/admin/workflows', markers: ['Workflow node canvas', 'Test run panel'] }
];

describe('App routing and layouts', () => {
  afterEach(() => {
    cleanup();
    useSessionStore.getState().logout();
    vi.restoreAllMocks();
  });

  it('renders the public home page with all design navigation entries', () => {
    renderAt('/');

    const header = screen.getByRole('banner', { name: 'World Cup 2026 public navigation' });
    expect(header).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 1, name: 'World Cup 2026 Data Center' })).toBeInTheDocument();
    expect(within(header).getByRole('link', { name: 'Competition' })).toHaveAttribute('href', '/competitions/1');
    expect(within(header).getByRole('link', { name: 'Teams' })).toHaveAttribute('href', '/teams/10');
    expect(within(header).getByRole('link', { name: 'Players' })).toHaveAttribute('href', '/players/100');
    expect(within(header).getByRole('link', { name: 'Matches' })).toHaveAttribute('href', '/matches');
    expect(within(header).getByRole('link', { name: 'Compare' })).toHaveAttribute('href', '/compare');
    expect(within(header).getByRole('link', { name: 'Insights' })).toHaveAttribute('href', '/insights/bench-impact');
  });

  it('renders the public home page with design concept sections', () => {
    renderAt('/');

    expect(screen.queryByTestId('public-rail-navigation')).not.toBeInTheDocument();
    expect(screen.getByTestId('public-immersive-home')).toBeInTheDocument();
    expect(screen.getByTestId('public-stadium-hero')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Featured Matches' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Top Teams' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Star Players' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Data Integrity' })).toBeInTheDocument();
  });

  it('hydrates the public home page from the local mock API snapshot', () => {
    renderAt('/');

    expect(screen.getByText('Mock API Snapshot')).toBeInTheDocument();
    expect(screen.getByText('Canada vs Mexico')).toBeInTheDocument();
    expect(screen.getAllByText('MetLife Stadium').length).toBeGreaterThan(0);
    expect(screen.getByText('Data freshness 42s')).toBeInTheDocument();
  });

  it('hydrates public detail routes from mock API responses while backend integration is pending', async () => {
    renderAt('/teams/10');

    expect(await screen.findByText('Mock API response')).toBeInTheDocument();
    expect(screen.getByText('Argentina')).toBeInTheDocument();
    expect(screen.getByText('Formation 4-3-3')).toBeInTheDocument();
    expect(screen.getByText('11 starters')).toBeInTheDocument();
  });

  it('hydrates competition and player public routes from mock API payloads', async () => {
    const competitionRender = renderAt('/competitions/1');

    expect(await screen.findByText('Mock competition API')).toBeInTheDocument();
    expect(screen.getByText('48 qualified teams')).toBeInTheDocument();
    expect(screen.getByText('16 host cities')).toBeInTheDocument();
    competitionRender.unmount();

    renderAt('/players/100');

    expect(await screen.findByText('Mock player API')).toBeInTheDocument();
    expect(screen.getByText('Lionel Messi')).toBeInTheDocument();
    expect(screen.getByText('Evidence score 94%')).toBeInTheDocument();
  });

  it('renders planned insight pages with mock analytical API payloads', async () => {
    renderAt('/compare?teamA=10&teamB=11');

    expect(await screen.findByText('Mock comparison API')).toBeInTheDocument();
    expect(screen.getByText('Argentina +3.7')).toBeInTheDocument();
    expect(screen.getByText('France bench edge after 70m')).toBeInTheDocument();
  });

  it.each(publicPages)('renders $heading with its planned static modules', ({ path, heading, modules }) => {
    renderAt(path);

    expect(screen.getByRole('heading', { level: 1, name: heading })).toBeInTheDocument();
    for (const moduleName of modules) {
      expect(screen.getByRole('heading', { name: moduleName })).toBeInTheDocument();
    }
  });

  it.each(publicPages)('renders $heading with its page-specific design surface', ({ path, testId, designSections }) => {
    renderAt(path);

    expect(screen.getByTestId(testId)).toBeInTheDocument();
    for (const section of designSections) {
      expect(screen.getByRole('heading', { name: section })).toBeInTheDocument();
    }
  });

  it('renders the team formation without duplicate React key warnings', () => {
    const consoleError = vi.spyOn(console, 'error').mockImplementation(() => undefined);

    renderAt('/teams/10');

    const messages = consoleError.mock.calls.map((call) => call.join(' ')).join('\n');
    expect(messages).not.toContain('Encountered two children with the same key');
  });

  it('renders competition stage counts without fractional team values', () => {
    renderAt('/competitions/1');

    expect(screen.queryByText('10.666666666666666 Teams')).not.toBeInTheDocument();
    expect(screen.getByText('8 Teams')).toBeInTheDocument();
  });

  it('renders admin pages inside the admin workspace shell for authenticated users', () => {
    useSessionStore.getState().setSession(adminSession);
    renderAt('/admin/reviews');

    expect(screen.getByRole('complementary', { name: 'Admin navigation' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 1, name: 'Review Queue' })).toBeInTheDocument();
    expect(screen.getByText('Table-first workflow with filters, batch actions, and a detail panel reserved for API data.')).toBeInTheDocument();
  });

  it('hydrates admin workflow pages from local mock admin API records', async () => {
    useSessionStore.getState().setSession(adminSession);
    renderAt('/admin/data-operations');

    expect(await screen.findByText('Mock API response')).toBeInTheDocument();
    expect(screen.getByText('Source adapter sync backlog')).toBeInTheDocument();
    expect(screen.getByText('Updated 42 sec ago')).toBeInTheDocument();
  });

  it('hydrates the admin command center from a mock dashboard API snapshot', () => {
    useSessionStore.getState().setSession(adminSession);
    renderAt('/admin');

    expect(screen.getByText('Mock dashboard API')).toBeInTheDocument();
    expect(screen.getAllByText('Projection integrity drift').length).toBeGreaterThan(0);
    expect(screen.getByText('Freshness SLA 97%')).toBeInTheDocument();
    expect(screen.getByText('Updated 42 sec ago')).toBeInTheDocument();
  });

  it('hydrates the review queue workbench from mock review API records', () => {
    useSessionStore.getState().setSession(adminSession);
    renderAt('/admin/reviews');

    expect(screen.getByText('Mock review API')).toBeInTheDocument();
    expect(screen.getAllByText('Evidence diff requires second source').length).toBeGreaterThan(0);
    expect(screen.getByText('Reviewer confidence 91%')).toBeInTheDocument();
    expect(screen.getByText('Updated 42 sec ago')).toBeInTheDocument();
  });

  it('hydrates evidence, source, and rule admin pages from page-specific mock records', () => {
    useSessionStore.getState().setSession(adminSession);
    const evidenceRender = renderAt('/admin/evidence');

    expect(screen.getByText('Official lineup PDF requires citation')).toBeInTheDocument();
    expect(screen.getByText('Updated 42 sec ago')).toBeInTheDocument();
    evidenceRender.unmount();

    const sourcesRender = renderAt('/admin/sources');
    expect(screen.getByText('FIFA official feed freshness audit')).toBeInTheDocument();
    sourcesRender.unmount();

    renderAt('/admin/rules');
    expect(screen.getByText('Auto-approve threshold calibration')).toBeInTheDocument();
  });

  it('filters admin workflow rows from URL search params and can reset filters', async () => {
    const user = userEvent.setup();
    useSessionStore.getState().setSession(adminSession);
    renderAt('/admin/publication?status=blocked');

    expect(screen.getByText('Status: blocked')).toBeInTheDocument();
    expect(screen.getByText('Squad profile refresh')).toBeInTheDocument();
    expect(screen.queryByText('Daily fixture update')).not.toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Reset filters' }));

    expect(screen.queryByText('Status: blocked')).not.toBeInTheDocument();
    expect(screen.getByText('Daily fixture update')).toBeInTheDocument();
  });

  it('shows public page loading, empty, and error states for API-backed routes', () => {
    const loadingRender = renderAt('/teams/10?state=loading');

    expect(screen.getByRole('status', { name: 'Loading public page data' })).toBeInTheDocument();
    loadingRender.unmount();

    const emptyRender = renderAt('/teams/10?state=empty');
    expect(screen.getByRole('heading', { name: 'No published data yet' })).toBeInTheDocument();
    emptyRender.unmount();

    renderAt('/teams/10?state=error');
    expect(screen.getByRole('alert')).toHaveTextContent('Unable to load public data');
  });

  it('renders admin review queue with design concept workbench sections', () => {
    useSessionStore.getState().setSession(adminSession);
    renderAt('/admin/reviews');

    expect(screen.getByTestId('admin-ops-shell')).toBeInTheDocument();
    expect(screen.getByTestId('admin-stadium-topbar')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'REVIEW QUEUE' })).toBeInTheDocument();
    expect(screen.getByText('Filters')).toBeInTheDocument();
    expect(screen.getByText('Evidence Summary')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Approve Fact' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Reject Fact' })).toBeInTheDocument();
  });

  it.each(adminPages)('renders the v1.0 admin route $path', ({ path, heading }) => {
    useSessionStore.getState().setSession(adminSession);
    renderAt(path);

    expect(screen.getByRole('heading', { level: 1, name: heading })).toBeInTheDocument();
    expect(screen.getByText('API integration pending')).toBeInTheDocument();
  });

  it.each(adminPages)('renders $heading with a page-specific admin surface', ({ path, surface, sections }) => {
    useSessionStore.getState().setSession(adminSession);
    renderAt(path);

    expect(screen.getByTestId(surface)).toBeInTheDocument();
    for (const section of sections) {
      expect(screen.getByRole('heading', { name: section })).toBeInTheDocument();
    }
  });

  it.each(adminExperiencePages)('renders a dedicated admin UI experience for $path', ({ path, markers }) => {
    useSessionStore.getState().setSession(adminSession);
    renderAt(path);

    expect(screen.getByTestId('admin-page-experience')).toBeInTheDocument();
    for (const marker of markers) {
      expect(screen.getAllByText(marker).length).toBeGreaterThan(0);
    }
  });

  it('exposes all UI design admin routes in navigation', () => {
    useSessionStore.getState().setSession(adminSession);
    renderAt('/admin');

    const nav = screen.getByRole('navigation', { name: 'Admin sections' });
    expect(within(nav).getByRole('link', { name: /Monitoring/i })).toHaveAttribute('href', '/admin/monitoring');
    expect(within(nav).getByRole('link', { name: /Workflows/i })).toHaveAttribute('href', '/admin/workflows');
  });

  it('renders admin workflow pages without authentication while UI preview mode is active', () => {
    renderAt('/admin/reviews');

    expect(screen.getByRole('heading', { level: 1, name: 'Review Queue' })).toBeInTheDocument();
    expect(screen.queryByRole('heading', { level: 1, name: 'Admin Login' })).not.toBeInTheDocument();
  });

  it('renders the admin root without authentication while UI preview mode is active', () => {
    renderAt('/admin');

    expect(screen.getByRole('heading', { level: 1, name: 'Operations Command Center' })).toBeInTheDocument();
  });

  it('logs in and opens the admin workspace', async () => {
    const user = userEvent.setup();
    globalThis.fetch = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({
        success: true,
        code: '0',
        message: 'ok',
        data: adminSession,
        traceId: 'trace-login'
      }), { status: 200, headers: { 'Content-Type': 'application/json' } })
    );

    renderAt('/admin/login');

    await user.type(screen.getByLabelText('Username'), 'admin');
    await user.type(screen.getByLabelText('Password'), 'secret');
    await user.click(screen.getByRole('button', { name: 'Sign in' }));

    expect(await screen.findByRole('heading', { level: 1, name: 'Operations Command Center' })).toBeInTheDocument();
    expect(useSessionStore.getState().accessToken).toBe('token-1');
  });

  it('shows backend login errors with trace id', async () => {
    const user = userEvent.setup();
    globalThis.fetch = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({
        success: false,
        code: 'UNAUTHORIZED',
        message: 'bad credentials',
        data: null,
        traceId: 'trace-denied'
      }), { status: 401, headers: { 'Content-Type': 'application/json' } })
    );

    renderAt('/admin/login');

    await user.type(screen.getByLabelText('Username'), 'admin');
    await user.type(screen.getByLabelText('Password'), 'wrong');
    await user.click(screen.getByRole('button', { name: 'Sign in' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('bad credentials');
    expect(screen.getByText(/UNAUTHORIZED.*trace-denied/)).toBeInTheDocument();
  });

  it('shows a useful not found page for unknown routes', () => {
    renderAt('/missing-route');

    expect(screen.getByRole('heading', { level: 1, name: 'Page not found' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Back to home' })).toHaveAttribute('href', '/');
  });
});
