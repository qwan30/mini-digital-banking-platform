import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import React from 'react';
import { BalanceChart } from '../balance-chart';

// Mock recharts to avoid SSR rendering issues in test
vi.mock('recharts', () => ({
  ResponsiveContainer: ({ children }: { children: React.ReactNode }) => (
    <div data-testid="chart-container">{children}</div>
  ),
  AreaChart: ({ children }: { children: React.ReactNode }) => (
    <div data-testid="area-chart">{children}</div>
  ),
  Area: () => <div data-testid="area" />,
  XAxis: () => <div data-testid="x-axis" />,
  YAxis: () => <div data-testid="y-axis" />,
  Tooltip: () => <div data-testid="tooltip" />,
}));

describe('BalanceChart', () => {
  const mockData = [
    { date: 'Jan', balance: 100000 },
    { date: 'Feb', balance: 250000 },
    { date: 'Mar', balance: 180000 },
    { date: 'Apr', balance: 350000 },
  ];

  it('should render chart with data', () => {
    render(<BalanceChart data={mockData} />);
    expect(screen.getByTestId('chart-container')).toBeDefined();
    expect(screen.getByTestId('area-chart')).toBeDefined();
  });

  it('should show empty state when data is empty', () => {
    render(<BalanceChart data={[]} />);
    expect(screen.getByText('No balance history data yet')).toBeDefined();
  });

  it('should render with default VND currency', () => {
    render(<BalanceChart data={mockData} />);
    expect(screen.getByTestId('area')).toBeDefined();
  });
});
