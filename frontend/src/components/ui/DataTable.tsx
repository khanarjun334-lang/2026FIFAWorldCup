import { useEffect, useMemo, useState, type ReactNode } from 'react';
import { ChevronDown, ChevronLeft, ChevronRight, ChevronsUpDown, ChevronUp } from 'lucide-react';
import { Button } from './Button';
import { EmptyState, ErrorState, Skeleton } from './Feedback';

type RowId = string | number;

export type DataTableColumn<T> = {
  key: keyof T | string;
  header: string;
  render?: (row: T) => ReactNode;
  sortable?: boolean;
  sortValue?: (row: T) => string | number | null | undefined;
};

type SortDirection = 'asc' | 'desc';

export type DataTableBatchAction<T extends { id: RowId }> = {
  label: string;
  onSelect: (ids: RowId[]) => void;
  variant?: 'primary' | 'secondary' | 'ghost' | 'danger' | 'success';
};

type DataTableError = {
  code?: string;
  description: string;
  title: string;
  traceId?: string;
};

function readCell<T>(row: T, key: keyof T | string) {
  return row[key as keyof T];
}

function sortPrimitive(value: unknown) {
  if (value === null || value === undefined) {
    return '';
  }
  return typeof value === 'number' ? value : String(value).toLocaleLowerCase();
}

export function DataTable<T extends { id: RowId }>({
  batchActions = [],
  columns,
  emptyText = 'No records found',
  error,
  getRowLabel,
  isLoading = false,
  onRetry,
  pageSize,
  rows,
  selectable = false
}: {
  batchActions?: DataTableBatchAction<T>[];
  columns: DataTableColumn<T>[];
  emptyText?: string;
  error?: DataTableError;
  getRowLabel?: (row: T) => string;
  isLoading?: boolean;
  onRetry?: () => void;
  pageSize?: number;
  rows: T[];
  selectable?: boolean;
}) {
  const firstSortable = columns.find((column) => column.sortable);
  const [sortKey, setSortKey] = useState<string | null>(firstSortable ? String(firstSortable.key) : null);
  const [sortDirection, setSortDirection] = useState<SortDirection>('asc');
  const [page, setPage] = useState(1);
  const [selectedIds, setSelectedIds] = useState<Set<RowId>>(() => new Set());

  const sortedRows = useMemo(() => {
    if (!sortKey) {
      return rows;
    }
    const column = columns.find((item) => String(item.key) === sortKey);
    if (!column) {
      return rows;
    }
    return [...rows].sort((left, right) => {
      const leftValue = sortPrimitive(column.sortValue ? column.sortValue(left) : readCell(left, column.key));
      const rightValue = sortPrimitive(column.sortValue ? column.sortValue(right) : readCell(right, column.key));
      const result = typeof leftValue === 'number' && typeof rightValue === 'number'
        ? leftValue - rightValue
        : String(leftValue).localeCompare(String(rightValue));
      return sortDirection === 'asc' ? result : -result;
    });
  }, [columns, rows, sortDirection, sortKey]);

  const effectivePageSize = pageSize && pageSize > 0 ? pageSize : sortedRows.length || 1;
  const pageCount = Math.max(1, Math.ceil(sortedRows.length / effectivePageSize));
  const currentPage = Math.min(page, pageCount);
  const pageRows = sortedRows.slice((currentPage - 1) * effectivePageSize, currentPage * effectivePageSize);
  const selectedVisibleRows = pageRows.filter((row) => selectedIds.has(row.id));
  const allVisibleSelected = pageRows.length > 0 && selectedVisibleRows.length === pageRows.length;
  const tableColumns = `${selectable ? '44px ' : ''}${columns.map(() => 'minmax(0, 1fr)').join(' ')}`;

  useEffect(() => {
    setPage(1);
  }, [rows, pageSize]);

  useEffect(() => {
    setSelectedIds((current) => {
      const validIds = new Set(rows.map((row) => row.id));
      return new Set([...current].filter((id) => validIds.has(id)));
    });
  }, [rows]);

  function toggleSort(column: DataTableColumn<T>) {
    const key = String(column.key);
    if (!column.sortable) {
      return;
    }
    if (sortKey === key) {
      setSortDirection((current) => current === 'asc' ? 'desc' : 'asc');
      return;
    }
    setSortKey(key);
    setSortDirection('asc');
  }

  function toggleRow(row: T, checked: boolean) {
    setSelectedIds((current) => {
      const next = new Set(current);
      if (checked) {
        next.add(row.id);
      } else {
        next.delete(row.id);
      }
      return next;
    });
  }

  function toggleVisibleRows(checked: boolean) {
    setSelectedIds((current) => {
      const next = new Set(current);
      for (const row of pageRows) {
        if (checked) {
          next.add(row.id);
        } else {
          next.delete(row.id);
        }
      }
      return next;
    });
  }

  if (isLoading) {
    return <Skeleton label="Loading table data" />;
  }

  if (error) {
    return (
      <ErrorState
        code={error.code}
        description={error.description}
        title={error.title}
        traceId={error.traceId}
        action={onRetry ? <Button variant="secondary" onClick={onRetry}>Retry</Button> : undefined}
      />
    );
  }

  if (rows.length === 0) {
    return (
      <EmptyState
        title={emptyText}
        description="Adjust filters or add records when the API data is available."
      />
    );
  }

  return (
    <div className="data-table-container">
      {selectable && selectedIds.size > 0 && (
        <div className="data-table-toolbar">
          <strong>{selectedIds.size} selected</strong>
          <div className="data-table-actions">
            {batchActions.map((action) => (
              <Button
                key={action.label}
                variant={action.variant ?? 'secondary'}
                onClick={() => action.onSelect([...selectedIds])}
              >
                {action.label}
              </Button>
            ))}
          </div>
        </div>
      )}

      <div className="data-table" role="table">
        <div role="row" className="data-table-row data-table-head" style={{ gridTemplateColumns: tableColumns }}>
          {selectable && (
            <span role="columnheader">
              <input
                aria-label="Select all visible rows"
                checked={allVisibleSelected}
                onChange={(event) => toggleVisibleRows(event.currentTarget.checked)}
                type="checkbox"
              />
            </span>
          )}
          {columns.map((column) => {
            const key = String(column.key);
            const isSorted = sortKey === key;
            const SortIcon = isSorted ? sortDirection === 'asc' ? ChevronUp : ChevronDown : ChevronsUpDown;
            return (
              <span role="columnheader" key={key}>
                {column.sortable ? (
                  <button
                    aria-label={`Sort by ${column.header}`}
                    className="data-table-sort-button"
                    onClick={() => toggleSort(column)}
                    type="button"
                  >
                    <span>{column.header}</span>
                    <SortIcon size={14} aria-hidden="true" />
                  </button>
                ) : column.header}
              </span>
            );
          })}
        </div>
        {pageRows.map((row) => {
          const label = getRowLabel?.(row) ?? String(readCell(row, columns[0]?.key ?? 'id') ?? row.id);
          return (
            <div role="row" className="data-table-row" key={row.id} style={{ gridTemplateColumns: tableColumns }}>
              {selectable && (
                <span role="cell">
                  <input
                    aria-label={`Select ${label}`}
                    checked={selectedIds.has(row.id)}
                    onChange={(event) => toggleRow(row, event.currentTarget.checked)}
                    type="checkbox"
                  />
                </span>
              )}
              {columns.map((column) => (
                <span role="cell" key={String(column.key)}>
                  {column.render ? column.render(row) : String(readCell(row, column.key) ?? '')}
                </span>
              ))}
            </div>
          );
        })}
      </div>

      {pageCount > 1 && (
        <div className="data-table-pagination" aria-label="Table pagination">
          <Button
            variant="ghost"
            icon={ChevronLeft}
            disabled={currentPage === 1}
            onClick={() => setPage((value) => Math.max(1, value - 1))}
          >
            Previous
          </Button>
          <span>Page {currentPage} of {pageCount}</span>
          <Button
            variant="ghost"
            icon={ChevronRight}
            disabled={currentPage === pageCount}
            onClick={() => setPage((value) => Math.min(pageCount, value + 1))}
          >
            Next page
          </Button>
        </div>
      )}
    </div>
  );
}
