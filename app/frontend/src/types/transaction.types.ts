export type TransactionType =
  | 'DEPOSIT'
  | 'WITHDRAW'
  | 'TRANSFER_DEBIT'
  | 'TRANSFER_CREDIT'

export interface Transaction {
  transactionId:        string
  type:                 TransactionType
  amount:               string  // ⚠️ Always string
  balanceBefore:        string
  balanceAfter:         string
  currency:             string
  counterpartAccountId?: string
  reference?:           string
  createdAt:            string
}
