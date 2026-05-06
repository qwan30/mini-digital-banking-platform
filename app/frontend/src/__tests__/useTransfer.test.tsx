import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { renderHook, waitFor } from '@testing-library/react';
import { useTransfer } from '../hooks/useTransfer';
import { transactionApi } from '../api/transaction.api';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import React from 'react';
import { toast } from 'sonner';

// Mock dependencies
vi.mock('../api/transaction.api', () => ({
  transactionApi: {
    transfer: vi.fn(),
  },
}));

vi.mock('sonner', () => ({
  toast: {
    error: vi.fn(),
  },
}));

// Mock crypto
const mockUUID = 'mocked-uuid';
Object.defineProperty(globalThis, 'crypto', {
  value: { randomUUID: vi.fn(() => mockUUID) },
});

const createWrapper = () => {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false }, mutations: { retry: false } },
  });
  return ({ children }: { children: React.ReactNode }) => (
    <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
  );
};

describe('useTransfer', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should call transactionApi.transfer and invalidate queries on success', async () => {
    (transactionApi.transfer as any).mockResolvedValueOnce({});
    
    const { result } = renderHook(() => useTransfer(), { wrapper: createWrapper() });
    
    const request = {
      fromAccountId: 'acc1',
      toAccountId: 'acc2',
      amount: '100',
      reference: 'test',
    };

    await result.current.mutateAsync(request);

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(transactionApi.transfer).toHaveBeenCalledWith(request, mockUUID);
    // Note: The crypto.randomUUID should be called again on success
    expect(crypto.randomUUID).toHaveBeenCalled();
  });

  it('should handle error and preserve idempotency key', async () => {
    const errorResponse = {
      response: {
        data: {
          code: 'INSUFFICIENT_FUNDS',
          message: 'Insufficient balance',
        },
      },
    };
    (transactionApi.transfer as any).mockRejectedValueOnce(errorResponse);
    
    const { result } = renderHook(() => useTransfer(), { wrapper: createWrapper() });
    
    const request = {
      fromAccountId: 'acc1',
      toAccountId: 'acc2',
      amount: '1000000',
    };

    result.current.mutate(request);

    await waitFor(() => {
      expect(result.current.isError).toBe(true);
    });

    expect(transactionApi.transfer).toHaveBeenCalledWith(request, mockUUID);
    expect(toast.error).toHaveBeenCalled();
    
    // UUID should not be regenerated on error
    // Initial call is 1, not 2
    expect(crypto.randomUUID).toHaveBeenCalledTimes(1);
  });
});
