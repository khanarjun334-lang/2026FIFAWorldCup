import { type ReactNode } from 'react';
import { type LucideIcon, Loader2 } from 'lucide-react';

type ButtonVariant = 'primary' | 'secondary' | 'ghost' | 'danger' | 'success';

type SharedButtonProps = {
  children: ReactNode;
  icon?: LucideIcon;
  isLoading?: boolean;
  variant?: ButtonVariant;
};

type ButtonProps = SharedButtonProps &
  Omit<React.ButtonHTMLAttributes<HTMLButtonElement>, keyof SharedButtonProps>;

export function Button(props: ButtonProps) {
  const {
    children,
    className,
    icon: Icon,
    isLoading = false,
    variant = 'primary',
    type = 'button',
    ...rest
  } = props;
  const loadingLabel = typeof children === 'string' ? `${children}中` : 'Loading';

  return (
    <button
      className={['button', `button-${variant}`, className].filter(Boolean).join(' ')}
      disabled={isLoading || rest.disabled}
      aria-busy={isLoading || undefined}
      aria-label={isLoading ? loadingLabel : undefined}
      type={type}
      {...rest}
    >
      {isLoading ? <Loader2 className="button-spinner" size={16} aria-hidden={true} /> : Icon ? <Icon size={16} aria-hidden={true} /> : null}
      <span>{children}</span>
    </button>
  );
}

export function IconButton({
  icon: Icon,
  label,
  variant = 'secondary',
  ...props
}: Omit<React.ButtonHTMLAttributes<HTMLButtonElement>, 'children'> & {
  icon: LucideIcon;
  label: string;
  variant?: ButtonVariant;
}) {
  return (
    <button
      className={['icon-button', `button-${variant}`].join(' ')}
      aria-label={label}
      title={label}
      type="button"
      {...props}
    >
      <Icon size={18} aria-hidden={true} />
    </button>
  );
}
