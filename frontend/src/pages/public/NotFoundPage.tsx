import { Link } from 'react-router-dom';
import { PublicLayout } from '../../layouts/PublicLayout';

export function NotFoundPage() {
  return (
    <PublicLayout>
      <section className="content-panel content-panel-dark">
        <p className="eyebrow">Route guard</p>
        <h1>Page not found</h1>
        <p>The requested page is not part of the v1.0 navigation scope.</p>
        <Link className="button button-secondary" to="/">Back to home</Link>
      </section>
    </PublicLayout>
  );
}
