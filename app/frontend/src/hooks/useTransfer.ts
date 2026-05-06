import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useRef } from 'react';
import { transactionApi, TransferRequest } from '@/api/transaction.api';
import { accountKeys } from './useAccounts';
import { toast } from 'sonner';
import { parseApiError, getUserMessage } from '@/lib/error-messages';

export function useTransfer() {
  const qc = useQueryClient();
  // Idempotency key: same key on error retry, new key on success
  const keyRef = useRef<string | null>(null);
  if (!keyRef.current) {
    keyRef.current = crypto.randomUUID();
  }

  const mutation = useMutation({
    mutationFn: (body: TransferRequest) =>
      transactionApi.transfer(body, keyRef.current as string),
    onSuccess: () => {
      // Generate new key for next transfer
      keyRef.current = crypto.randomUUID();
      // Invalidate all account balances
      qc.invalidateQueries({ queryKey: accountKeys.all });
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
