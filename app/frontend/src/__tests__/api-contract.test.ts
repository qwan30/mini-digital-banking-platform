import { beforeEach, describe, expect, it, vi } from 'vitest';
import { accountApi } from '@/api/account.api';
import { loginApi } from '@/api/auth.api';
import { apiClient } from '@/api/client';
import { transactionApi, TransferRequest } from '@/api/transaction.api';
import type { MockedFunction } from 'vitest';

vi.mock('@/api/client', () => ({
  apiClient: {
    get: vi.fn(),
    post: vi.fn(),
  },
}));

describe('API contract clients', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('login unwraps ApiResponse<TokenResponse>', async () => {
    const postMock = apiClient.post as MockedFunction<typeof apiClient.post>;
    postMock.mockResolvedValueOnce({
      data: {
        data: {
          accessToken: 'access-token',
          tokenType: 'Bearer',
          expiresIn: 3600,
          refreshToken: 'refresh-token',
        },
        meta: { requestId: 'req-1', timestamp: '2026-05-23T00:00:00Z' },
      },
    });

    const result = await loginApi('user@example.com', 'P@ssw0rd123');

    expect(apiClient.post).toHaveBeenCalledWith('/auth/login', {
      email: 'user@example.com',
      password: 'P@ssw0rd123',
    });
    expect(result).toEqual({
      accessToken: 'access-token',
      tokenType: 'Bearer',
      expiresIn: 3600,
      refreshToken: 'refresh-token',
    });
  });

  it('createAccount sends accountType in backend request body', async () => {
    const postMock = apiClient.post as MockedFunction<typeof apiClient.post>;
    postMock.mockResolvedValueOnce({
      data: {
        data: {
          accountId: 'account-1',
          accountNumber: 'ACC-0001',
          accountType: 'CURRENT',
          balance: 0,
          currency: 'VND',
          status: 'ACTIVE',
          createdAt: '2026-05-23T00:00:00Z',
        },
        meta: { requestId: 'req-2', timestamp: '2026-05-23T00:00:00Z' },
      },
    });

    const result = await accountApi.createAccount({
      accountType: 'CURRENT',
      currency: 'VND',
    });

    expect(apiClient.post).toHaveBeenCalledWith('/accounts', {
      accountType: 'CURRENT',
      currency: 'VND',
    });
    expect(result.accountType).toBe('CURRENT');
  });

  it('getHistory returns the backend list envelope without pagination metadata', async () => {
    const envelope = {
      data: [
        {
          transactionId: 'tx-1',
          accountId: 'account-1',
          type: 'DEPOSIT',
          amount: 100,
          balanceBefore: 0,
          balanceAfter: 100,
          description: 'Initial deposit',
          createdAt: '2026-05-23T00:00:00Z',
        },
      ],
      meta: { requestId: 'req-3', timestamp: '2026-05-23T00:00:00Z' },
    };
    const getMock = apiClient.get as MockedFunction<typeof apiClient.get>;
    getMock.mockResolvedValueOnce({ data: envelope });

    const result = await transactionApi.getHistory('account-1', { type: 'DEPOSIT' });

    expect(apiClient.get).toHaveBeenCalledWith('/accounts/account-1/transactions', {
      params: { type: 'DEPOSIT' },
    });
    expect(result).toEqual(envelope);
    expect(result).not.toHaveProperty('pagination');
  });

  it('transfer sends only the backend request fields and keeps the transfer envelope', async () => {
    const envelope = {
      data: {
        transferId: 'transfer-1',
        fromAccountId: 'account-1',
        toAccountId: 'account-2',
        amount: 500,
        senderBalanceAfter: 1500,
        receiverBalanceAfter: 800,
        createdAt: '2026-05-23T00:00:00Z',
      },
      meta: { requestId: 'req-4', timestamp: '2026-05-23T00:00:00Z' },
    };
    const postMock = apiClient.post as MockedFunction<typeof apiClient.post>;
    postMock.mockResolvedValueOnce({ data: envelope });

    const requestWithReference: TransferRequest & { reference: string } = {
      fromAccountId: 'account-1',
      toAccountId: 'account-2',
      amount: 500,
      reference: 'frontend note',
    };

    const result = await transactionApi.transfer(
      requestWithReference,
      'idem-key-1'
    );

    expect(apiClient.post).toHaveBeenCalledWith(
      '/transactions/transfer',
      {
        fromAccountId: 'account-1',
        toAccountId: 'account-2',
        amount: 500,
      },
      {
        headers: { 'X-Idempotency-Key': 'idem-key-1' },
      }
    );
    expect(result).toEqual(envelope);
  });
});
