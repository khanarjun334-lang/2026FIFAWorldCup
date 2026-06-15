import { render, screen } from '@testing-library/react';
import { Download } from 'lucide-react';
import { Button, IconButton } from './Button';

describe('Button components', () => {
  it('renders variants and loading state with accessible status', () => {
    render(<Button variant="primary" isLoading>保存</Button>);

    const button = screen.getByRole('button', { name: '保存中' });
    expect(button).toBeDisabled();
    expect(button).toHaveAttribute('aria-busy', 'true');
  });

  it('requires an accessible label for icon buttons', () => {
    render(<IconButton label="导出报表" icon={Download} />);

    expect(screen.getByRole('button', { name: '导出报表' })).toBeInTheDocument();
  });
});
