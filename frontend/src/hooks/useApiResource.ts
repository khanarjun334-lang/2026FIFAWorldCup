import { useCallback, useEffect, useRef, useState, type DependencyList } from 'react';

type ApiResourceState<T> = {
  data: T | null;
  error: Error | null;
  isLoading: boolean;
  reload: () => void;
};

function toError(value: unknown) {
  return value instanceof Error ? value : new Error(String(value));
}

export function useApiResource<T>(loader: () => Promise<T>, dependencies: DependencyList): ApiResourceState<T> {
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState<Error | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [reloadToken, setReloadToken] = useState(0);
  const requestId = useRef(0);

  const reload = useCallback(() => {
    setReloadToken((value) => value + 1);
  }, []);

  useEffect(() => {
    const currentRequest = requestId.current + 1;
    requestId.current = currentRequest;
    setIsLoading(true);
    setError(null);

    loader()
      .then((result) => {
        if (requestId.current === currentRequest) {
          setData(result);
        }
      })
      .catch((caught) => {
        if (requestId.current === currentRequest) {
          setError(toError(caught));
        }
      })
      .finally(() => {
        if (requestId.current === currentRequest) {
          setIsLoading(false);
        }
      });
  // The caller controls loader stability through the provided dependency list.
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...dependencies, reloadToken]);

  return { data, error, isLoading, reload };
}
