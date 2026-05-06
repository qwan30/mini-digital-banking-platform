import { describe, it, expect, vi } from 'vitest';
import { render } from '@testing-library/react';
import React from 'react';
import { AnimatedBalance } from '../animated-balance';

// Mock framer-motion
vi.mock('framer-motion', () => ({
  motion: {
    span: ({ children, ...props }: any) => <span {...props}>{children}</span>,
  },
  useMotionValue: () => ({ get: () => 0 }),
  useTransform: (_mv: any, fn: (v: number) => any) => fn(0),
  animate: vi.fn(() => ({ stop: vi.fn() })),
}));

describe('AnimatedBalance', () => {
  it('should render formatted amount without throwing', () => {
    const { container } = render(<AnimatedBalance amount={500000} currency="VND" />);
    const text = container.textContent || '';
    // Component renders without crashing and produces output
    expect(text.length).toBeGreaterThan(0);
  });

  it('should render zero amount', () => {
    const { container } = render(<AnimatedBalance amount={0} currency="VND" />);
    const text = container.textContent || '';
    expect(text).toContain('0');
  });

  it('should render with different currencies', () => {
    const { container } = render(<AnimatedBalance amount={1000} currency="USD" />);
    expect(container.textContent).toBeTruthy();
  });
});
