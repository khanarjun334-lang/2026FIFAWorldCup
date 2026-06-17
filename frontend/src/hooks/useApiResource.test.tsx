import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { useApiResource } from './useApiResource';

function ResourceProbe({ loader }: { loader: () => Promise<string> }) {
  const { data, error, isLoading, reload } = useApiResource(loader, []);

  if (isLoading) {
    return <p role="status">Loading</p>;
  }

  if (error) {
    return (
      <div role="alert">
        <span>{error.message}</span>
        <button onClick={reload} type="button">Retry</button>
      </div>
    );
  }

  return <p>{data}</p>;
}

describe('useApiResource', () => {
  it('loads resource data and exposes loading state', async () => {
    const loader = vi.fn().mockResolvedValue('published team');

    render(<ResourceProbe loader={loader} />);

    expect(screen.getByRole('status')).toHaveTextContent('Loading');
    expect(await screen.findByText('published team')).toBeInTheDocument();
    expect(loader).toHaveBeenCalledTimes(1);
  });

  it('exposes errors and can retry the loader', async () => {
    const user = userEvent.setup();
    const loader = vi.fn()
      .mockRejectedValueOnce(new Error('API unavailable'))
      .mockResolvedValueOnce('recovered');

    render(<ResourceProbe loader={loader} />);

    expect(await screen.findByRole('alert')).toHaveTextContent('API unavailable');
    await user.click(screen.getByRole('button', { name: 'Retry' }));

    await waitFor(() => expect(screen.getByText('recovered')).toBeInTheDocument());
    expect(loader).toHaveBeenCalledTimes(2);
  });
});
