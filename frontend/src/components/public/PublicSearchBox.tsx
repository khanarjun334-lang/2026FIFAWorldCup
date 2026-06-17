import { Search } from 'lucide-react';
import { type FormEvent, useState } from 'react';
import { Link } from 'react-router-dom';
import { type PublicSearchEntityType, type PublicSearchResponse } from '../../api/public';
import { mockPublicApi } from '../../mocks/platformMockData';

const defaultTypes: PublicSearchEntityType[] = ['competition', 'team', 'player', 'match'];

export function PublicSearchBox({
  search = mockPublicApi.search
}: {
  search?: (query: { q: string; types: PublicSearchEntityType[] }) => Promise<PublicSearchResponse>;
}) {
  const [keyword, setKeyword] = useState('');
  const [results, setResults] = useState<PublicSearchResponse['list']>([]);
  const [message, setMessage] = useState('Search players, teams, matches...');
  const [isLoading, setIsLoading] = useState(false);
  const hasPanelContent = message !== 'Search players, teams, matches...' || results.length > 0;

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const q = keyword.trim();

    if (q.length < 2) {
      setResults([]);
      setMessage('Enter at least 2 characters to search published data.');
      return;
    }

    setIsLoading(true);
    setMessage('Searching published snapshots...');
    try {
      const response = await search({ q, types: defaultTypes });
      setResults(response.list);
      setMessage(response.list.length > 0 ? `${response.list.length} results found` : 'No published results found.');
    } catch {
      setResults([]);
      setMessage('Search API unavailable. Try again after the backend is running.');
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <form className="public-search public-search-form" role="search" onSubmit={handleSubmit}>
      <Search size={16} aria-hidden="true" />
      <input
        aria-label="Search public data"
        onChange={(event) => setKeyword(event.currentTarget.value)}
        placeholder="Search players, teams, matches..."
        type="search"
        value={keyword}
      />
      <button type="submit" disabled={isLoading}>{isLoading ? 'Searching' : 'Search'}</button>
      <div
        className={['public-search-popover', hasPanelContent ? 'public-search-popover-visible' : undefined].filter(Boolean).join(' ')}
        role="status"
        aria-live="polite"
      >
        <span>{message}</span>
        {results.length > 0 && (
          <div className="public-search-results">
            {results.map((result) => (
              <Link
                aria-label={`${result.title} ${result.subtitle}`}
                key={`${result.type}-${result.id}`}
                to={result.targetUrl}
              >
                <strong>{result.title}</strong>
                <small>{result.subtitle}</small>
              </Link>
            ))}
          </div>
        )}
      </div>
    </form>
  );
}
