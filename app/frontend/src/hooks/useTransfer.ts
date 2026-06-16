import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { transactionApi, TransferRequest } from '@/api/transaction.api';
import { accountKeys } from './useAccounts';
import { transactionKeys } from './useTransactions';
import { toast } from 'sonner';
import { parseApiError, getUserMessage } from '@/lib/error-messages';

export function useTransfer() {
  const qc = useQueryClient();
  const [idempotencyKey, setIdempotencyKey] = useState(() => crypto.randomUUID());

  const mutation = useMutation({
    mutationFn: (body: TransferRequest) =>
      transactionApi.transfer(body, idempotencyKey),
    onSuccess: (_response, request) => {
      // Generate new key for next transfer
      setIdempotencyKey(crypto.randomUUID());
      // Invalidate all account balances
      qc.invalidateQueries({ queryKey: accountKeys.all });
      qc.invalidateQueries({ queryKey: accountKeys.detail(request.fromAccountId) });
      qc.invalidateQueries({ queryKey: accountKeys.detail(request.toAccountId) });
      qc.invalidateQueries({ queryKey: transactionKeys.histories(request.fromAccountId) });
      qc.invalidateQueries({ queryKey: transactionKeys.histories(request.toAccountId) });
    },
    onError: (error) => {
      // Keep same key — user retry should be idempotent
      const parsed = parseApiError(error);
      if (parsed.code !== 'VALIDATION_ERROR') {
        toast.error(getUserMessage(parsed.code));
      }
    },
  });

  return mutation;
}
