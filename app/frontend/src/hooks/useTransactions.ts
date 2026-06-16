import { useQuery, keepPreviousData } from '@tanstack/react-query'
import { transactionApi, TransactionHistoryParams } from '@/api/transaction.api'

export const transactionKeys = {
  all: () => ['transactions'] as const,
  histories: (accountId: string) => ['transactions', 'history', accountId] as const,
  history: (accountId: string, params?: TransactionHistoryParams) =>
    [...transactionKeys.histories(accountId), params ?? {}] as const,
  byId: (id: string) => ['transactions', 'detail', id] as const,
}

export function useTransactionHistory(
  accountId: string,
  params: TransactionHistoryParams = {}
) {
  return useQuery({
    queryKey: transactionKeys.history(accountId, params),
    queryFn: () => transactionApi.getHistory(accountId, params),
    placeholderData: keepPreviousData,
    enabled: !!accountId,
  })
}

export function useTransaction(id: string) {
  return useQuery({
    queryKey: transactionKeys.byId(id),
    queryFn: () => transactionApi.getById(id).then(r => r.data),
    enabled: !!id,
  })
}
