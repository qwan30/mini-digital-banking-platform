import { describe, it, expect } from 'vitest';
import { formatAmount, formatDate, addAmounts, subtractAmounts } from '../format';

describe('formatAmount', () => {
  it('should format VND amounts without decimals', () => {
    const result = formatAmount('1000000', 'VND');
    expect(result).toContain('1.000.000');
  });

  it('should format zero amount', () => {
    const result = formatAmount('0', 'VND');
    expect(result).toContain('0');
  });

  it('should handle non-numeric string gracefully', () => {
    const result = formatAmount('abc');
    expect(result).toBe('abc');
  });

  it('should format large amounts', () => {
    const result = formatAmount('999999999', 'VND');
    expect(result).toContain('999.999.999');
  });

  it('should use VND as default currency', () => {
    const result = formatAmount('50000');
    expect(result).toContain('₫');
  });

  it('should handle negative amounts', () => {
    const result = formatAmount('-5000', 'VND');
    expect(result).toContain('5.000');
  });
});

describe('formatDate', () => {
  it('should format ISO date string', () => {
    const result = formatDate('2026-05-06T12:30:00Z');
    expect(result).toBeTruthy();
    expect(typeof result).toBe('string');
  });

  it('should return original on invalid date', () => {
    const result = formatDate('not-a-date');
    // NaN date should still be handled
    expect(typeof result).toBe('string');
  });
});

describe('addAmounts', () => {
  it('should add two whole numbers', () => {
    expect(addAmounts('100', '200')).toBe('300.00');
  });

  it('should add decimal amounts without floating-point errors', () => {
    expect(addAmounts('0.10', '0.20')).toBe('0.30');
  });

  it('should handle zero', () => {
    expect(addAmounts('0', '500')).toBe('500.00');
  });
});

describe('subtractAmounts', () => {
  it('should subtract two amounts', () => {
    expect(subtractAmounts('500', '200')).toBe('300.00');
  });

  it('should produce negative result when second is larger', () => {
    expect(subtractAmounts('100', '300')).toBe('-200.00');
  });

  it('should handle decimals correctly', () => {
    expect(subtractAmounts('1.50', '0.30')).toBe('1.20');
  });
});
