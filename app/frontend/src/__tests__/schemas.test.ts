import { describe, it, expect } from 'vitest';
import { transferSchema } from '../lib/schemas/transfer.schema';
import { depositSchema } from '../lib/schemas/deposit.schema';
import { withdrawSchema } from '../lib/schemas/withdraw.schema';

describe('Zod Schemas', () => {
  describe('transferSchema', () => {
    it('should validate a correct transfer payload', () => {
      const data = {
        fromAccountId: '123e4567-e89b-12d3-a456-426614174000',
        toAccountId: '123e4567-e89b-12d3-a456-426614174001',
        amount: '1,000.50',
        reference: 'Test transfer',
      };
      const result = transferSchema.safeParse(data);
      expect(result.success).toBe(true);
    });

    it('should fail if amount is 0 or less', () => {
      const data = {
        fromAccountId: '123e4567-e89b-12d3-a456-426614174000',
        toAccountId: '123e4567-e89b-12d3-a456-426614174001',
        amount: '0',
      };
      const result = transferSchema.safeParse(data);
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('Amount must be greater than 0');
      }
    });

    it('should fail if fromAccountId and toAccountId are the same', () => {
      const data = {
        fromAccountId: '123e4567-e89b-12d3-a456-426614174000',
        toAccountId: '123e4567-e89b-12d3-a456-426614174000',
        amount: '100',
      };
      const result = transferSchema.safeParse(data);
      expect(result.success).toBe(false);
      if (!result.success) {
        expect(result.error.issues[0].message).toBe("Can't transfer to the same account");
      }
    });
  });

  describe('depositSchema', () => {
    it('should validate correct amount', () => {
      const result = depositSchema.safeParse({ amount: '5,000' });
      expect(result.success).toBe(true);
    });

    it('should fail on invalid amount', () => {
      const result = depositSchema.safeParse({ amount: '-500' });
      expect(result.success).toBe(false);
    });
  });

  describe('withdrawSchema', () => {
    it('should validate amount within balance limit', () => {
      const schema = withdrawSchema('10000');
      const result = schema.safeParse({ amount: '5,000' });
      expect(result.success).toBe(true);
    });

    it('should fail if amount exceeds balance limit', () => {
      const schema = withdrawSchema('1000');
      const result = schema.safeParse({ amount: '1,001' });
      expect(result.success).toBe(false);
    });
  });
});
