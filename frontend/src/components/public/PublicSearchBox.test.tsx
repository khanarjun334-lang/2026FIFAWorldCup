import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import { PublicSearchBox } from './PublicSearchBox';

describe('PublicSearchBox', () => {
  it('searches public entities and renders navigable results', async () => {
    const user = userEvent.setup();
    const search = vi.fn().mockResolvedValue({
      list: [
        { type: 'team', id: 10, title: 'Argentina', subtitle: 'Team', targetUrl: '/teams/10' },
        { type: 'match', id: 1000, title: 'Argentina vs France', subtitle: 'Group A', targetUrl: '/matches/1000' }
      ]
    });

    render(
      <MemoryRouter>
        <PublicSearchBox search={search} />
      </MemoryRouter>
    );

    await user.type(screen.getByRole('searchbox', { name: 'Search public data' }), 'Argentina');
    await user.click(screen.getByRole('button', { name: 'Search' }));

    expect(search).toHaveBeenCalledWith({ q: 'Argentina', types: ['competition', 'team', 'player', 'match'] });
    expect(await screen.findByRole('link', { name: 'Argentina Team' })).toHaveAttribute('href', '/teams/10');
    expect(screen.getByRole('link', { name: 'Argentina vs France Group A' })).toHaveAttribute('href', '/matches/1000');
  });

  it('does not call the API for one-character keywords', async () => {
    const user = userEvent.setup();
    const search = vi.fn();

    render(
      <MemoryRouter>
        <PublicSearchBox search={search} />
      </MemoryRouter>
    );

    await user.type(screen.getByRole('searchbox', { name: 'Search public data' }), 'A');
    await user.click(screen.getByRole('button', { name: 'Search' }));

    await waitFor(() => expect(screen.getByText('Enter at least 2 characters to search published data.')).toBeInTheDocument());
    expect(search).not.toHaveBeenCalled();
  });
});
