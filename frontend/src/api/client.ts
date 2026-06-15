export type HealthResponse = {
  status: string;
  service: string;
  timestamp: string;
};

export type ApiResponse<T> = {
  success: boolean;
  code: string;
  message: string;
  data: T;
  traceId?: string;
};

type ApiClientOptions = {
  baseUrl?: string;
  fetcher?: typeof fetch;
  getToken?: () => string | null | undefined;
};

type RequestOptions = Omit<RequestInit, 'headers'> & {
  headers?: Record<string, string>;
};

export class ApiError extends Error {
  code: string;
  data: unknown;
  status: number;
  traceId?: string;

  constructor({
    code,
    data,
    message,
    status,
    traceId
  }: {
    code: string;
    data?: unknown;
    message: string;
    status: number;
    traceId?: string;
  }) {
    super(message);
    this.name = 'ApiError';
    this.code = code;
    this.data = data;
    this.status = status;
    this.traceId = traceId;
  }
}

function hasApiResponseShape(value: unknown): value is ApiResponse<unknown> {
  return Boolean(
    value &&
    typeof value === 'object' &&
    'success' in value &&
    'code' in value &&
    'message' in value
  );
}

function buildUrl(path: string, baseUrl?: string) {
  if (!baseUrl || /^https?:\/\//.test(path)) {
    return path;
  }
  return new URL(path, baseUrl).toString();
}

async function readPayload(response: Response) {
  const contentType = response.headers.get('Content-Type') ?? '';
  if (contentType.includes('application/json')) {
    return response.json() as Promise<unknown>;
  }
  const text = await response.text();
  return text || null;
}

export function createApiClient({ baseUrl, fetcher, getToken }: ApiClientOptions = {}) {
  return {
    async request<T>(path: string, options: RequestOptions = {}): Promise<T> {
      const headers: Record<string, string> = {
        Accept: 'application/json',
        ...options.headers
      };

      const token = getToken?.();
      if (token && path.startsWith('/api/admin')) {
        headers.Authorization = `Bearer ${token}`;
      }

      if (options.body && !(options.body instanceof FormData) && !headers['Content-Type']) {
        headers['Content-Type'] = 'application/json';
      }

      const transport = fetcher ?? globalThis.fetch;
      const response = await transport(buildUrl(path, baseUrl), {
        ...options,
        headers
      });
      const payload = await readPayload(response);

      if (hasApiResponseShape(payload)) {
        if (!response.ok || payload.success === false) {
          throw new ApiError({
            code: payload.code,
            data: payload.data,
            message: payload.message,
            status: response.status,
            traceId: payload.traceId
          });
        }
        return payload.data as T;
      }

      if (!response.ok) {
        throw new ApiError({
          code: `HTTP_${response.status}`,
          data: payload,
          message: `Request failed with status ${response.status}`,
          status: response.status
        });
      }

      return payload as T;
    }
  };
}

const defaultApiClient = createApiClient();

export function apiRequest<T>(path: string, options?: RequestOptions): Promise<T> {
  return defaultApiClient.request<T>(path, options);
}

export async function fetchHealth(): Promise<HealthResponse> {
  return apiRequest<HealthResponse>('/api/health');
}
