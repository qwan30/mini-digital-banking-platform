import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi, beforeEach } from 'vitest';

import { TransactionsTable } from '../transactions-table';
import { useTransactionHistory } from '@/hooks/useTransactions';

vi.mock('@/hooks/useTransactions', () => ({
  useTransactionHistory: vi.fn(),
}));

vi.mock('../transaction-detail', () => ({
  TransactionDetail: () => null,
}));

describe('TransactionsTable', () => {
  beforeEach(() => {
    vi.mocked(useTransactionHistory).mockReturnValue({
      data: {
        data: [
          {
            transactionId: '33333333-3333-4333-8333-333333333201',
            accountId: '11111111-1111-4111-8111-111111111111',
            type: 'DEPOSIT',
            amount: 500000,
            balanceBefore: 50000,
            balanceAfter: 550000,
            currency: 'VND',
            description: 'Salary deposit',
            createdAt: '2026-05-23T00:00:00Z',
          },
        ],
        meta: { requestId: 'transactions-table-test', timestamp: '2026-05-23T00:00:00Z' },
      },
      isLoading: false,
      isError: false,
    } as unknown as ReturnType<typeof useTransactionHistory>);
  });

  it('renders transaction list envelope data without pagination controls', () => {
    render(<TransactionsTable accountId="11111111-1111-4111-8111-111111111111" />);

    expect(screen.getByText('Salary deposit')).toBeInTheDocument();
    expect(screen.getByText('Total 1 transactions')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /next/i })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /previous/i })).not.toBeInTheDocument();
  });
});
