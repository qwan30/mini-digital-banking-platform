import { describe, it, expect, vi } from 'vitest';
import { parseApiError, getUserMessage, ERROR_MESSAGES } from '../error-messages';

// Mock axios
vi.mock('axios', () => ({
  default: {
    isAxiosError: (error: unknown) =>
      typeof error === 'object' && error !== null && 'isAxiosError' in error && error.isAxiosError === true,
  },
  isAxiosError: (error: unknown) =>
    typeof error === 'object' && error !== null && 'isAxiosError' in error && error.isAxiosError === true,
}));

describe('parseApiError', () => {
  it('should parse axios error with response data', () => {
    const axiosError = {
      isAxiosError: true,
      response: {
        status: 422,
        data: {
          error: {
            code: 'INSUFFICIENT_BALANCE',
            message: 'Not enough balance',
            details: [{ field: 'amount', message: 'Too high' }],
          },
        },
      },
    };
    const parsed = parseApiError(axiosError);
    expect(parsed.code).toBe('INSUFFICIENT_BALANCE');
    expect(parsed.status).toBe(422);
    expect(parsed.details).toHaveLength(1);
  });

  it('should return UNKNOWN_ERROR for axios error without code', () => {
    const axiosError = {
      isAxiosError: true,
      response: {
        status: 500,
        data: {},
      },
    };
    const parsed = parseApiError(axiosError);
    expect(parsed.code).toBe('UNKNOWN_ERROR');
    expect(parsed.status).toBe(500);
  });

  it('should return NETWORK_ERROR for non-axios errors', () => {
    const parsed = parseApiError(new Error('Network fail'));
    expect(parsed.code).toBe('NETWORK_ERROR');
    expect(parsed.status).toBe(0);
  });

  it('should return NETWORK_ERROR for null/undefined', () => {
    const parsed = parseApiError(null);
    expect(parsed.code).toBe('NETWORK_ERROR');
  });
});

describe('getUserMessage', () => {
  it('should return mapped message for known code', () => {
    expect(getUserMessage('INSUFFICIENT_BALANCE')).toBe(
      ERROR_MESSAGES['INSUFFICIENT_BALANCE']
    );
  });

  it('should return INTERNAL_ERROR message for unknown code', () => {
    expect(getUserMessage('TOTALLY_UNKNOWN')).toBe(
      ERROR_MESSAGES['INTERNAL_ERROR']
    );
  });

  it('should cover all 11 documented error codes', () => {
    const knownCodes = [
      'INSUFFICIENT_BALANCE',
      'ACCOUNT_NOT_ACTIVE',
      'SELF_TRANSFER_NOT_ALLOWED',
      'NOT_FOUND',
      'DUPLICATE_EMAIL',
      'INVALID_CREDENTIALS',
      'UNAUTHORIZED',
      'FORBIDDEN',
      'VALIDATION_ERROR',
      'NETWORK_ERROR',
      'INTERNAL_ERROR',
    ];
    for (const code of knownCodes) {
      expect(ERROR_MESSAGES[code]).toBeDefined();
      expect(getUserMessage(code)).toBe(ERROR_MESSAGES[code]);
    }
  });
});
