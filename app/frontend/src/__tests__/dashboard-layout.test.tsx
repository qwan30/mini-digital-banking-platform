import { render, screen } from '@testing-library/react';
import React from 'react';
import { describe, expect, it, vi } from 'vitest';

import DashboardLayout from '@/app/dashboard/layout';

vi.mock('next/navigation', () => ({
  usePathname: () => '/dashboard',
  useRouter: () => ({ push: vi.fn() }),
}));

vi.mock('next/link', () => ({
  default: ({ children, href, ...props }: React.AnchorHTMLAttributes<HTMLAnchorElement>) => (
    <a href={href} {...props}>
      {children}
    </a>
  ),
}));

vi.mock('motion/react', () => ({
  motion: {
    div: ({ children, ...props }: React.HTMLAttributes<HTMLDivElement>) => (
      <div {...props}>{children}</div>
    ),
  },
}));

vi.mock('@/store/auth.store', () => ({
  useAuthStore: () => ({
    user: {
      fullName: 'Test User',
      email: 'user@minibank.test',
    },
    logout: vi.fn(),
  }),
}));

describe('DashboardLayout', () => {
  it('highlights the active dashboard route', () => {
    render(
      <DashboardLayout>
        <div>Dashboard content</div>
      </DashboardLayout>
    );

    const dashboardLinks = screen.getAllByRole('link', { name: 'Dashboard' });
    expect(dashboardLinks.some(link => link.className.includes('text-primary-foreground'))).toBe(true);
  });

  it('uses implemented application routes in primary navigation', () => {
    render(
      <DashboardLayout>
        <div>Dashboard content</div>
      </DashboardLayout>
    );

    expect(screen.getAllByRole('link', { name: 'Accounts' })[0]).toHaveAttribute('href', '/accounts');
    expect(screen.getAllByRole('link', { name: 'Transfer' })[0]).toHaveAttribute('href', '/transfer');
    expect(screen.getAllByRole('link', { name: 'Profile' })[0]).toHaveAttribute('href', '/profile');
    expect(screen.queryByRole('link', { name: 'Transactions' })).not.toBeInTheDocument();
  });
});
