import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import type { MockedFunction } from 'vitest';
import { renderHook, waitFor } from '@testing-library/react';
import { useTransfer } from '../hooks/useTransfer';
import { accountKeys } from '../hooks/useAccounts';
import { transactionKeys } from '../hooks/useTransactions';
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
  function Wrapper({ children }: { children: React.ReactNode }) {
    return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>;
  }
  return { Wrapper, queryClient };
};

describe('useTransfer', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should call transactionApi.transfer and invalidate queries on success', async () => {
    const transferMock = transactionApi.transfer as MockedFunction<typeof transactionApi.transfer>;
    transferMock.mockResolvedValueOnce({
      data: {
        transferId: 'transfer-1',
        fromAccountId: 'acc1',
        toAccountId: 'acc2',
        amount: 100,
        senderBalanceAfter: 900,
        receiverBalanceAfter: 100,
        createdAt: '2026-05-23T00:00:00Z',
      },
      meta: { requestId: 'req-1', timestamp: '2026-05-23T00:00:00Z' },
    });
    
    const { Wrapper, queryClient } = createWrapper();
    const invalidateSpy = vi.spyOn(queryClient, 'invalidateQueries');
    const { result } = renderHook(() => useTransfer(), { wrapper: Wrapper });
    
    const request = {
      fromAccountId: 'acc1',
      toAccountId: 'acc2',
      amount: '100',
    };

    await result.current.mutateAsync(request);

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(transactionApi.transfer).toHaveBeenCalledWith(request, mockUUID);
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: accountKeys.all });
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: accountKeys.detail('acc1') });
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: accountKeys.detail('acc2') });
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: transactionKeys.histories('acc1') });
    expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: transactionKeys.histories('acc2') });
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
    const transferMock = transactionApi.transfer as MockedFunction<typeof transactionApi.transfer>;
    transferMock.mockRejectedValueOnce(errorResponse);
    
    const { Wrapper } = createWrapper();
    const { result } = renderHook(() => useTransfer(), { wrapper: Wrapper });
    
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
