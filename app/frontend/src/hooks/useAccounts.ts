import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { accountApi } from '@/api/account.api'
import { transactionKeys } from './useTransactions'
import { toast } from 'sonner'
import { parseApiError, getUserMessage } from '@/lib/error-messages'

export const accountKeys = {
  all: ['accounts'] as const,
  details: () => [...accountKeys.all, 'detail'] as const,
  detail: (id: string) => [...accountKeys.details(), id] as const,
}

export function useAccounts() {
  return useQuery({
    queryKey: accountKeys.all,
    queryFn: () => accountApi.getAccounts(),
  })
}

export function useAccount(accountId: string) {
  return useQuery({
    queryKey: accountKeys.detail(accountId),
    queryFn: () => accountApi.getAccountDetails(accountId),
    enabled: !!accountId,
  })
}

export function useCreateAccount() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (data: { type: 'CHECKING' | 'SAVINGS', currency: string }) => 
      accountApi.createAccount(data.type), // API currently only takes type
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: accountKeys.all })
    },
  })
}

export function useDeposit(accountId: string) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (amount: string) => accountApi.deposit(accountId, amount),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: accountKeys.all })
      queryClient.invalidateQueries({ queryKey: accountKeys.detail(accountId) })
      queryClient.invalidateQueries({ queryKey: transactionKeys.history(accountId) })
      toast.success('Deposit successful')
    },
    onError: (error) => {
      const parsed = parseApiError(error)
      if (parsed.code !== 'VALIDATION_ERROR') {
        toast.error(getUserMessage(parsed.code))
      }
    }
  })
}

export function useWithdraw(accountId: string) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (amount: string) => accountApi.withdraw(accountId, amount),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: accountKeys.all })
      queryClient.invalidateQueries({ queryKey: accountKeys.detail(accountId) })
      queryClient.invalidateQueries({ queryKey: transactionKeys.history(accountId) })
      toast.success('Withdrawal successful')
    },
    onError: (error) => {
      const parsed = parseApiError(error)
      if (parsed.code !== 'VALIDATION_ERROR') {
        toast.error(getUserMessage(parsed.code))
      }
    }
  })
}
