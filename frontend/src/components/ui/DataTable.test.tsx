import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { vi } from 'vitest';
import { DataTable } from './DataTable';

const rows = [
  { id: '1', item: 'Daily fixture update', owner: 'Publisher', status: 'Ready' },
  { id: '2', item: 'Squad profile refresh', owner: 'Review team', status: 'Blocked' },
  { id: '3', item: 'Evidence citation patch', owner: 'Ops lead', status: 'Draft' }
];

describe('DataTable', () => {
  it('sorts rows by sortable column headers', async () => {
    const user = userEvent.setup();

    render(
      <DataTable
        columns={[
          { key: 'item', header: 'Item', sortable: true },
          { key: 'owner', header: 'Owner', sortable: true },
          { key: 'status', header: 'Status' }
        ]}
        rows={rows}
      />
    );

    await user.click(screen.getByRole('button', { name: 'Sort by Owner' }));

    const renderedRows = screen.getAllByRole('row').slice(1);
    expect(within(renderedRows[0]).getByText('Ops lead')).toBeInTheDocument();
    expect(within(renderedRows[1]).getByText('Publisher')).toBeInTheDocument();
    expect(within(renderedRows[2]).getByText('Review team')).toBeInTheDocument();
  });

  it('supports pagination and row selection for batch actions', async () => {
    const user = userEvent.setup();
    const batchAction = vi.fn();

    render(
      <DataTable
        columns={[
          { key: 'item', header: 'Item' },
          { key: 'owner', header: 'Owner' },
          { key: 'status', header: 'Status' }
        ]}
        rows={rows}
        getRowLabel={(row) => row.item}
        pageSize={2}
        selectable
        batchActions={[{ label: 'Assign owner', onSelect: batchAction }]}
      />
    );

    expect(screen.getByText('Page 1 of 2')).toBeInTheDocument();
    expect(screen.queryByText('Evidence citation patch')).not.toBeInTheDocument();

    await user.click(screen.getByRole('checkbox', { name: 'Select Daily fixture update' }));
    expect(screen.getByText('1 selected')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Assign owner' }));
    expect(batchAction).toHaveBeenCalledWith(['1']);

    await user.click(screen.getByRole('button', { name: 'Next page' }));
    expect(screen.getByText('Page 2 of 2')).toBeInTheDocument();
    expect(screen.getByText('Evidence citation patch')).toBeInTheDocument();
  });

  it('renders loading and error states with retry', async () => {
    const user = userEvent.setup();
    const retry = vi.fn();
    const { rerender } = render(
      <DataTable columns={[{ key: 'item', header: 'Item' }]} rows={[]} isLoading />
    );

    expect(screen.getByRole('status', { name: 'Loading table data' })).toBeInTheDocument();

    rerender(
      <DataTable
        columns={[{ key: 'item', header: 'Item' }]}
        error={{ title: 'Unable to load records', description: 'Try again later', code: 'FETCH_FAILED' }}
        onRetry={retry}
        rows={[]}
      />
    );

    expect(screen.getByRole('alert')).toHaveTextContent('Unable to load records');
    await user.click(screen.getByRole('button', { name: 'Retry' }));
    expect(retry).toHaveBeenCalledTimes(1);
  });
});
