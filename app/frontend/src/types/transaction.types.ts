export type TransactionType =
  | 'DEPOSIT'
  | 'WITHDRAW'
  | 'TRANSFER_DEBIT'
  | 'TRANSFER_CREDIT'

export interface Transaction {
  transactionId: string
  accountId: string
  type: TransactionType
  amount: number
  balanceBefore: number
  balanceAfter: number
  currency?: string
  counterpartAccountId?: string
  description?: string
  createdAt: string
}
