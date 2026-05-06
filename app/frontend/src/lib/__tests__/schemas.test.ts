import { describe, it, expect } from 'vitest';
import { transferSchema } from '../../lib/schemas/transfer.schema';
import { depositSchema } from '../../lib/schemas/deposit.schema';
import { withdrawSchema } from '../../lib/schemas/withdraw.schema';

describe('transferSchema', () => {
  it('should accept valid transfer data', () => {
    const result = transferSchema.safeParse({
      fromAccountId: 'a1111111-1111-4111-a111-111111111111',
      toAccountId: 'b2222222-2222-4222-b222-222222222222',
      amount: '1,000',
      reference: 'Rent',
    });
    expect(result.success).toBe(true);
  });

  it('should reject empty fromAccountId', () => {
    const result = transferSchema.safeParse({
      fromAccountId: '',
      toAccountId: '22222222-2222-2222-2222-222222222222',
      amount: '1,000',
    });
    expect(result.success).toBe(false);
  });

  it('should reject empty toAccountId', () => {
    const result = transferSchema.safeParse({
      fromAccountId: '11111111-1111-1111-1111-111111111111',
      toAccountId: '',
      amount: '1,000',
    });
    expect(result.success).toBe(false);
  });

  it('should reject zero amount', () => {
    const result = transferSchema.safeParse({
      fromAccountId: 'a1111111-1111-4111-a111-111111111111',
      toAccountId: 'b2222222-2222-4222-b222-222222222222',
      amount: '0',
    });
    expect(result.success).toBe(false);
  });

  it('should reject negative amount', () => {
    const result = transferSchema.safeParse({
      fromAccountId: 'a1111111-1111-4111-a111-111111111111',
      toAccountId: 'b2222222-2222-4222-b222-222222222222',
      amount: '-500',
    });
    expect(result.success).toBe(false);
  });

  it('should reject self-transfer', () => {
    const sameId = 'a1111111-1111-4111-a111-111111111111';
    const result = transferSchema.safeParse({
      fromAccountId: sameId,
      toAccountId: sameId,
      amount: '500',
    });
    expect(result.success).toBe(false);
    if (!result.success) {
      expect(result.error.issues.some(i => i.message.includes('same account'))).toBe(true);
    }
  });

  it('should accept missing reference (optional)', () => {
    const result = transferSchema.safeParse({
      fromAccountId: 'a1111111-1111-4111-a111-111111111111',
      toAccountId: 'b2222222-2222-4222-b222-222222222222',
      amount: '100',
    });
    expect(result.success).toBe(true);
  });
});

describe('depositSchema', () => {
  it('should accept valid amount', () => {
    expect(depositSchema.safeParse({ amount: '5,000' }).success).toBe(true);
  });

  it('should accept amount without commas', () => {
    expect(depositSchema.safeParse({ amount: '5000' }).success).toBe(true);
  });

  it('should reject zero amount', () => {
    expect(depositSchema.safeParse({ amount: '0' }).success).toBe(false);
  });

  it('should reject negative amount', () => {
    expect(depositSchema.safeParse({ amount: '-100' }).success).toBe(false);
  });

  it('should reject empty string', () => {
    expect(depositSchema.safeParse({ amount: '' }).success).toBe(false);
  });

  it('should reject non-numeric string', () => {
    expect(depositSchema.safeParse({ amount: 'abc' }).success).toBe(false);
  });
});

describe('withdrawSchema', () => {
  const schema = withdrawSchema('10000');

  it('should accept amount within balance', () => {
    expect(schema.safeParse({ amount: '5,000' }).success).toBe(true);
  });

  it('should accept exact balance', () => {
    expect(schema.safeParse({ amount: '10,000' }).success).toBe(true);
  });

  it('should reject amount exceeding balance', () => {
    expect(schema.safeParse({ amount: '10,001' }).success).toBe(false);
  });

  it('should reject zero', () => {
    expect(schema.safeParse({ amount: '0' }).success).toBe(false);
  });

  it('should reject negative', () => {
    expect(schema.safeParse({ amount: '-500' }).success).toBe(false);
  });
});
