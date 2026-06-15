import { type FormEvent, useState } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import { createAuthApi } from '../../api/auth';
import { ApiError } from '../../api/client';
import { Button } from '../../components/ui/Button';
import { ErrorState } from '../../components/ui/Feedback';
import { useSessionStore } from '../../stores/sessionStore';

const authApi = createAuthApi();

export function AdminLoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const setSession = useSessionStore((state) => state.setSession);
  const isAuthenticated = useSessionStore((state) => state.isAuthenticated());
  const [error, setError] = useState<ApiError | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const from = typeof location.state === 'object' && location.state && 'from' in location.state
    ? String(location.state.from)
    : '/admin';

  if (isAuthenticated) {
    return <Navigate to="/admin" replace />;
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setIsSubmitting(true);

    const formData = new FormData(event.currentTarget);
    try {
      const session = await authApi.login({
        username: String(formData.get('username') ?? ''),
        password: String(formData.get('password') ?? '')
      });
      setSession(session);
      navigate(from, { replace: true });
    } catch (caught) {
      if (caught instanceof ApiError) {
        setError(caught);
      } else {
        setError(new ApiError({ code: 'LOGIN_FAILED', message: 'Unable to sign in', status: 0 }));
      }
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <div className="login-shell">
      <section className="login-panel">
        <p className="eyebrow">Data Operations</p>
        <h1>Admin Login</h1>
        <p>Sign in to continue to the operations workspace.</p>
        <form className="login-form" onSubmit={handleSubmit}>
          <label><span>Username</span><input name="username" autoComplete="username" /></label>
          <label><span>Password</span><input name="password" type="password" autoComplete="current-password" /></label>
          {error && <ErrorState code={error.code} description={error.message} title="Login failed" traceId={error.traceId} />}
          <Button isLoading={isSubmitting} type="submit">Sign in</Button>
        </form>
      </section>
    </div>
  );
}
