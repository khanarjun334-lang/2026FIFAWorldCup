import { type ReactNode } from 'react';

export type DataTableColumn<T> = {
  key: keyof T | string;
  header: string;
  render?: (row: T) => ReactNode;
};

export function DataTable<T extends { id: string | number }>({
  columns,
  emptyText = 'No records found',
  rows
}: {
  columns: DataTableColumn<T>[];
  emptyText?: string;
  rows: T[];
}) {
  if (rows.length === 0) {
    return <div className="empty-state">{emptyText}</div>;
  }

  return (
    <div className="data-table" role="table">
      <div role="row" className="data-table-row data-table-head">
        {columns.map((column) => (
          <span role="columnheader" key={String(column.key)}>{column.header}</span>
        ))}
      </div>
      {rows.map((row) => (
        <div role="row" className="data-table-row" key={row.id}>
          {columns.map((column) => (
            <span role="cell" key={String(column.key)}>
              {column.render ? column.render(row) : String(row[column.key as keyof T] ?? '')}
            </span>
          ))}
        </div>
      ))}
    </div>
  );
}
