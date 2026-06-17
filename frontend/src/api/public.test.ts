import { afterEach, describe, expect, it, vi } from 'vitest';
import { createPublicApi } from './public';

const originalFetch = globalThis.fetch;

afterEach(() => {
  globalThis.fetch = originalFetch;
  vi.restoreAllMocks();
});

function okResponse(data: unknown) {
  return new Response(JSON.stringify({
    success: true,
    code: '0',
    message: 'ok',
    data,
    traceId: 'trace-public'
  }), { status: 200, headers: { 'Content-Type': 'application/json' } });
}

describe('public api', () => {
  it('searches published public entities with keyword and type filters', async () => {
    const fetchSpy = vi.fn().mockResolvedValue(okResponse({
      list: [
        { type: 'team', id: 10, title: 'Argentina', subtitle: 'Team', targetUrl: '/teams/10' }
      ]
    }));
    globalThis.fetch = fetchSpy;

    const api = createPublicApi();
    const result = await api.search({ q: 'Argentina', types: ['team', 'player'] });

    expect(result.list[0].targetUrl).toBe('/teams/10');
    expect(fetchSpy).toHaveBeenCalledWith('/api/public/search?q=Argentina&types=team%2Cplayer', expect.objectContaining({
      headers: expect.objectContaining({ Accept: 'application/json' })
    }));
  });

  it('lists public matches with query params from the route state', async () => {
    const fetchSpy = vi.fn().mockResolvedValue(okResponse({
      page: 2,
      pageSize: 10,
      total: 30,
      list: [
        { id: 1000, competitionId: 1, homeTeamId: 10, awayTeamId: 11, homeTeamName: 'Argentina', awayTeamName: 'France', matchTime: '2026-06-12T19:00:00', venue: 'MetLife Stadium', stageName: 'Group A', status: 'SCHEDULED', score: null, keyEvents: [] }
      ]
    }));
    globalThis.fetch = fetchSpy;

    const api = createPublicApi();
    const result = await api.listMatches({ competitionId: 1, teamId: 10, status: 'SCHEDULED', page: 2, pageSize: 10 });

    expect(result.total).toBe(30);
    expect(fetchSpy).toHaveBeenCalledWith('/api/public/matches?competitionId=1&teamId=10&status=SCHEDULED&page=2&pageSize=10', expect.anything());
  });

  it('loads team detail, squad, and schedule from typed public endpoints', async () => {
    const fetchSpy = vi.fn()
      .mockResolvedValueOnce(okResponse({ id: 10, competitionId: 1, name: 'Argentina', country: 'Argentina', coachName: 'Lionel Scaloni', formation: '4-3-3', publishStatus: 'PUBLISHED' }))
      .mockResolvedValueOnce(okResponse({ teamId: 10, formation: '4-3-3', starters: [], substitutes: [] }))
      .mockResolvedValueOnce(okResponse({ page: 1, pageSize: 20, total: 0, list: [] }));
    globalThis.fetch = fetchSpy;

    const api = createPublicApi();
    const bundle = await api.getTeamBundle(10);

    expect(bundle.team.name).toBe('Argentina');
    expect(fetchSpy).toHaveBeenNthCalledWith(1, '/api/public/teams/10', expect.anything());
    expect(fetchSpy).toHaveBeenNthCalledWith(2, '/api/public/teams/10/squad', expect.anything());
    expect(fetchSpy).toHaveBeenNthCalledWith(3, '/api/public/teams/10/schedule', expect.anything());
  });
});
