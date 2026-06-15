import { afterEach, describe, expect, it, vi } from 'vitest';
import { ApiError, apiRequest, createApiClient } from './client';

const originalFetch = globalThis.fetch;

afterEach(() => {
  globalThis.fetch = originalFetch;
  vi.restoreAllMocks();
});
describe('api client', () => {
  it('unwraps the shared API response shape', async () => {
    globalThis.fetch = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({
        success: true,
        code: '0',
        message: 'ok',
        data: { status: 'UP' },
        traceId: 'trace-1'
      }), { status: 200, headers: { 'Content-Type': 'application/json' } })
    );

    const result = await apiRequest<{ status: string }>('/api/health');

    expect(result).toEqual({ status: 'UP' });
  });

  it('throws ApiError with backend code and trace id', async () => {
    globalThis.fetch = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({
        success: false,
        code: 'FORBIDDEN',
        message: '需要 Publisher 权限',
        data: null,
        traceId: 'trace-denied'
      }), { status: 403, headers: { 'Content-Type': 'application/json' } })
    );

    await expect(apiRequest('/api/admin/publications')).rejects.toMatchObject({
      code: 'FORBIDDEN',
      message: '需要 Publisher 权限',
      traceId: 'trace-denied',
      status: 403
    } satisfies Partial<ApiError>);
  });

  it('attaches admin bearer token when configured', async () => {
    const fetchSpy = vi.fn().mockResolvedValue(
      new Response(JSON.stringify({
        success: true,
        code: '0',
        message: 'ok',
        data: [],
        traceId: 'trace-admin'
      }), { status: 200, headers: { 'Content-Type': 'application/json' } })
    );
    globalThis.fetch = fetchSpy;

    const client = createApiClient({ getToken: () => 'admin-token' });
    await client.request('/api/admin/review-tasks');

    expect(fetchSpy).toHaveBeenCalledWith('/api/admin/review-tasks', expect.objectContaining({
      headers: expect.objectContaining({
        Authorization: 'Bearer admin-token'
      })
    }));
  });
});
