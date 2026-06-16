import { Sheet, SheetContent, SheetHeader, SheetTitle } from '@/components/ui/sheet'
import { Transaction } from '@/types/transaction.types'
import { formatAmount, formatDate } from '@/lib/format'
import { Badge } from '@/components/ui/badge'

interface TransactionDetailProps {
  transaction: Transaction | null
  onClose: () => void
}

export function TransactionDetail({ transaction, onClose }: TransactionDetailProps) {
  if (!transaction) return null

  const getTxTypeLabel = (type: string) => {
    switch (type) {
      case 'DEPOSIT': return 'Deposit'
      case 'WITHDRAW': return 'Withdraw'
      case 'TRANSFER_CREDIT': return 'Transfer In'
      case 'TRANSFER_DEBIT': return 'Transfer Out'
      default: return type
    }
  }

  const getAmountColor = (tx: Transaction) => {
    if (tx.type === 'DEPOSIT' || tx.type === 'TRANSFER_CREDIT') return 'text-green-600 dark:text-green-400'
    return 'text-foreground'
  }

  const getAmountSign = (tx: Transaction) => {
    if (tx.type === 'DEPOSIT' || tx.type === 'TRANSFER_CREDIT') return '+'
    if (tx.type === 'WITHDRAW' || tx.type === 'TRANSFER_DEBIT') return '−'
    return ''
  }

  return (
    <Sheet open={!!transaction} onOpenChange={(open) => !open && onClose()}>
      <SheetContent side="bottom" className="rounded-t-xl sm:side-right sm:rounded-none h-auto max-h-[90vh]">
        <SheetHeader className="mb-6">
          <SheetTitle className="text-center sm:text-left text-lg font-display">
            {getTxTypeLabel(transaction.type)}
          </SheetTitle>
        </SheetHeader>

        <div className="space-y-6">
          <div className="text-center sm:text-left">
            <div className={`text-4xl font-mono font-medium ${getAmountColor(transaction)}`}>
              {getAmountSign(transaction)}
              {formatAmount(transaction.amount, transaction.currency ?? 'VND')}
            </div>
            <div className="text-sm text-muted-foreground mt-1">
              {formatDate(transaction.createdAt)}
            </div>
          </div>

          <div className="space-y-4 border-t pt-4">
            <div className="flex justify-between items-center">
              <span className="text-sm text-muted-foreground">Status</span>
              <Badge variant="outline" className="bg-green-50 text-green-700 dark:bg-green-950 dark:text-green-400 border-green-200 dark:border-green-800">
                Completed
              </Badge>
            </div>

            <div className="flex justify-between items-center">
              <span className="text-sm text-muted-foreground">Balance After</span>
              <span className="font-mono">{formatAmount(transaction.balanceAfter, transaction.currency ?? 'VND')}</span>
            </div>

            {transaction.description && (
              <div className="flex flex-col gap-1">
                <span className="text-sm text-muted-foreground">Reference</span>
                <span className="text-sm">{transaction.description}</span>
              </div>
            )}

            {transaction.counterpartAccountId && (
              <div className="flex flex-col gap-1">
                <span className="text-sm text-muted-foreground">Related Account</span>
                <span className="font-mono text-sm">{transaction.counterpartAccountId}</span>
              </div>
            )}

            <div className="flex flex-col gap-1">
              <span className="text-sm text-muted-foreground">Transaction ID</span>
              <span className="font-mono text-xs text-muted-foreground break-all">{transaction.transactionId}</span>
            </div>
          </div>
        </div>
      </SheetContent>
    </Sheet>
  )
}
