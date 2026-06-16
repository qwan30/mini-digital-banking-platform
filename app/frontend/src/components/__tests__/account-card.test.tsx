import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import React from 'react';
import { AccountCard } from '../account-card';
import type { AccountResponse } from '@/api/account.api';

// Mock dependencies
vi.mock('framer-motion', () => ({
  motion: {
    span: ({ children, ...props }: React.HTMLAttributes<HTMLSpanElement>) => (
      <span {...props}>{children}</span>
    ),
  },
  useMotionValue: (v: number) => ({ get: () => v }),
  useTransform: (_value: unknown, fn: (v: number) => React.ReactNode) => fn(0),
  animate: vi.fn(() => ({ stop: vi.fn() })),
  AnimatePresence: ({ children }: { children: React.ReactNode }) => <>{children}</>,
}));

vi.mock('next/link', () => ({
  default: ({ children, href, ...props }: React.AnchorHTMLAttributes<HTMLAnchorElement>) => (
    <a href={href} {...props}>{children}</a>
  ),
}));

const mockAccount: AccountResponse = {
  accountId: 'acc-001',
  accountNumber: 'ACC-12345678',
  accountType: 'CHECKING',
  balance: 1500000,
  currency: 'VND',
  status: 'ACTIVE',
  createdAt: '2026-01-01T00:00:00Z',
  updatedAt: '2026-01-01T00:00:00Z',
};

describe('AccountCard', () => {
  it('should render account number', () => {
    render(<AccountCard account={mockAccount} />);
    expect(screen.getByText('ACC-12345678')).toBeDefined();
  });

  it('should render account status badge', () => {
    render(<AccountCard account={mockAccount} />);
    expect(screen.getByText('ACTIVE')).toBeDefined();
  });

  it('should render account type as a badge', () => {
    render(<AccountCard account={mockAccount} />);
    expect(screen.getByTestId('account-type-badge')).toHaveTextContent('CHECKING');
  });

  it('should render action buttons for active account', () => {
    render(<AccountCard account={mockAccount} />);
    expect(screen.getByText('Deposit')).toBeDefined();
    expect(screen.getByText('Withdraw')).toBeDefined();
    expect(screen.getByText('Transfer')).toBeDefined();
  });

  it('should link to account detail page', () => {
    render(<AccountCard account={mockAccount} />);
    const link = screen.getByText('ACC-12345678');
    expect(link.closest('a')?.getAttribute('href')).toBe('/accounts/acc-001');
  });
});
