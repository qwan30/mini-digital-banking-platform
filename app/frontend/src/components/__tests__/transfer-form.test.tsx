import { fireEvent, render, screen } from '@testing-library/react';
import React from 'react';
import { describe, expect, it, vi, beforeEach } from 'vitest';

import { TransferForm } from '../transfer-form';
import { useAccounts } from '@/hooks/useAccounts';
import { useTransfer } from '@/hooks/useTransfer';

vi.mock('motion/react', () => ({
  motion: {
    div: ({ children, ...props }: React.HTMLAttributes<HTMLDivElement>) => (
      <div {...props}>{children}</div>
    ),
  },
  AnimatePresence: ({ children }: { children: React.ReactNode }) => <>{children}</>,
}));

vi.mock('@/hooks/useAccounts', () => ({
  useAccounts: vi.fn(),
}));

vi.mock('@/hooks/useTransfer', () => ({
  useTransfer: vi.fn(),
}));

vi.mock('sonner', () => ({
  toast: {
    success: vi.fn(),
    error: vi.fn(),
  },
}));

vi.mock('next/navigation', () => ({
  useRouter: () => ({ push: vi.fn() }),
}));

const accounts = [
  {
    accountId: '11111111-1111-4111-8111-111111111111',
    accountNumber: '123456789',
    accountType: 'CHECKING',
    balance: 50000,
    currency: 'VND',
    status: 'ACTIVE',
    createdAt: '2026-05-23T00:00:00Z',
  },
];

describe('TransferForm', () => {
  beforeEach(() => {
    vi.mocked(useAccounts).mockReturnValue({
      data: accounts,
      isLoading: false,
    } as ReturnType<typeof useAccounts>);

    vi.mocked(useTransfer).mockReturnValue({
      mutate: vi.fn(),
      isPending: false,
    } as unknown as ReturnType<typeof useTransfer>);
  });

  it('validates required fields and shows inline errors before review', async () => {
    render(<TransferForm />);

    fireEvent.click(screen.getByRole('button', { name: /review/i }));

    expect(await screen.findByText('Select an account')).toBeInTheDocument();
    expect(screen.getByText('Recipient account is required')).toBeInTheDocument();
    expect(screen.getByText('Amount is required')).toBeInTheDocument();
  });
});
