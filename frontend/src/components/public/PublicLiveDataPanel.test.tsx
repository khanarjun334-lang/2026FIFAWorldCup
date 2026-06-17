import { render, screen } from '@testing-library/react';
import { type ReactNode } from 'react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { vi } from 'vitest';
import { PublicLiveDataPanel } from './PublicLiveDataPanel';

function renderAt(path: string, element: ReactNode) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <Routes>
        <Route path="/teams/:teamId" element={element} />
        <Route path="/matches" element={element} />
        <Route path="/matches/:matchId" element={element} />
      </Routes>
    </MemoryRouter>
  );
}

describe('PublicLiveDataPanel', () => {
  it('renders live team data from the public team bundle endpoint', async () => {
    const api = {
      getTeamBundle: vi.fn().mockResolvedValue({
        team: { id: 10, competitionId: 1, name: 'Argentina', country: 'Argentina', coachName: 'Lionel Scaloni', formation: '4-3-3', publishStatus: 'PUBLISHED' },
        squad: {
          teamId: 10,
          formation: '4-3-3',
          starters: [{ playerId: 100, name: 'Lionel Messi', position: 'RW', shirtNumber: 10, profileScore: 91 }],
          substitutes: []
        },
        schedule: { page: 1, pageSize: 20, total: 2, list: [] }
      })
    };

    renderAt('/teams/10', <PublicLiveDataPanel visual="team" api={api} />);

    expect(await screen.findByRole('heading', { name: 'Live published data' })).toBeInTheDocument();
    expect(screen.getByText('Argentina')).toBeInTheDocument();
    expect(screen.getByText('Formation 4-3-3')).toBeInTheDocument();
    expect(screen.getByText('1 starters')).toBeInTheDocument();
    expect(api.getTeamBundle).toHaveBeenCalledWith(10);
  });

  it('renders live match schedule rows from the public matches endpoint', async () => {
    const api = {
      listMatches: vi.fn().mockResolvedValue({
        page: 1,
        pageSize: 20,
        total: 1,
        list: [
          { id: 1000, competitionId: 1, homeTeamId: 10, awayTeamId: 11, homeTeamName: 'Argentina', awayTeamName: 'France', matchTime: '2026-06-12T19:00:00', venue: 'MetLife Stadium', stageName: 'Group A', status: 'SCHEDULED', score: null, keyEvents: [] }
        ]
      })
    };

    renderAt('/matches', <PublicLiveDataPanel visual="schedule" api={api} />);

    expect(await screen.findByText('1 published matches')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Argentina vs France Group A' })).toHaveAttribute('href', '/matches/1000');
    expect(api.listMatches).toHaveBeenCalledWith({ page: 1, pageSize: 5 });
  });

  it('keeps the page usable when live public data is unavailable', async () => {
    const api = {
      getMatch: vi.fn().mockRejectedValue(new Error('Backend offline'))
    };

    renderAt('/matches/1000', <PublicLiveDataPanel visual="match" api={api} />);

    expect(await screen.findByRole('alert')).toHaveTextContent('Live data unavailable');
    expect(screen.getByText('Static design preview remains available below.')).toBeInTheDocument();
  });
});
