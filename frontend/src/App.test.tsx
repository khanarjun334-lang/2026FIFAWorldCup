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
  { path: '/admin/settings', heading: 'System Settings', surface: 'admin-system-settings-surface', sections: ['Feature flags', 'Danger zone'] }
];

describe('App routing and layouts', () => {
  afterEach(() => {
    cleanup();
    useSessionStore.getState().logout();
    vi.restoreAllMocks();
  });

  it('renders the public home page with v1.0 navigation only', () => {
    renderAt('/');

    const header = screen.getByRole('banner', { name: 'World Cup 2026 public navigation' });
    expect(header).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 1, name: 'World Cup 2026 Data Center' })).toBeInTheDocument();
    expect(within(header).getByRole('link', { name: 'Competition' })).toHaveAttribute('href', '/competitions/1');
    expect(within(header).getByRole('link', { name: 'Teams' })).toHaveAttribute('href', '/teams/10');
    expect(within(header).getByRole('link', { name: 'Players' })).toHaveAttribute('href', '/players/100');
    expect(within(header).getByRole('link', { name: 'Matches' })).toHaveAttribute('href', '/matches');
    expect(screen.queryByRole('link', { name: /Compare/i })).not.toBeInTheDocument();
    expect(screen.queryByRole('link', { name: /Substitution Impact/i })).not.toBeInTheDocument();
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

  it('renders admin pages inside the admin workspace shell for authenticated users', () => {
    useSessionStore.getState().setSession(adminSession);
    renderAt('/admin/reviews');

    expect(screen.getByRole('complementary', { name: 'Admin navigation' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 1, name: 'Review Queue' })).toBeInTheDocument();
    expect(screen.getByText('Table-first workflow with filters, batch actions, and a detail panel reserved for API data.')).toBeInTheDocument();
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

  it('keeps v1.1 admin routes out of the current navigation', () => {
    useSessionStore.getState().setSession(adminSession);
    renderAt('/admin');

    const nav = screen.getByRole('navigation', { name: 'Admin sections' });
    expect(within(nav).queryByRole('link', { name: /Monitoring/i })).not.toBeInTheDocument();
    expect(within(nav).queryByRole('link', { name: /Workflows/i })).not.toBeInTheDocument();
  });

  it('redirects unauthenticated admin users to login', () => {
    renderAt('/admin/reviews');

    expect(screen.getByRole('heading', { level: 1, name: 'Admin Login' })).toBeInTheDocument();
    expect(screen.getByText('Sign in to continue to the operations workspace.')).toBeInTheDocument();
  });

  it('protects the admin root route', () => {
    renderAt('/admin');

    expect(screen.getByRole('heading', { level: 1, name: 'Admin Login' })).toBeInTheDocument();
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
