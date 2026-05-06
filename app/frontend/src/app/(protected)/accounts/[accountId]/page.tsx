'use client'

import React, { use } from 'react'
import Link from 'next/link'
import { ArrowLeft, ArrowDownToLine, ArrowUpFromLine, ArrowRightLeft, AlertCircle } from 'lucide-react'
import { useAccount } from '@/hooks/useAccounts'
import { AnimatedBalance } from '@/components/animated-balance'
import { TransactionsTable } from '@/components/transactions-table'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert'
import { Skeleton } from '@/components/ui/skeleton'

export default function AccountDetailPage({ params }: { params: Promise<{ accountId: string }> }) {
  const { accountId } = use(params)
  const { data: account, isLoading, isError } = useAccount(accountId)

  if (isLoading) {
    return (
      <div className="space-y-6">
        <Skeleton className="h-8 w-24" />
        <Skeleton className="h-24 w-full" />
        <Skeleton className="h-64 w-full" />
      </div>
    )
  }

  if (isError || !account) {
    return (
      <Alert variant="destructive">
        <AlertCircle className="h-4 w-4" />
        <AlertTitle>Error</AlertTitle>
        <AlertDescription>Failed to load account details.</AlertDescription>
      </Alert>
    )
  }

  const isSuspended = account.status === 'SUSPENDED'

  return (
    <div className="space-y-8 max-w-4xl mx-auto pb-16">
      <div className="flex items-center space-x-4">
        <Button variant="ghost" size="icon" asChild className="rounded-full shrink-0">
          <Link href="/dashboard">
            <ArrowLeft className="h-5 w-5" />
          </Link>
        </Button>
        <div>
          <div className="flex items-center gap-3">
            <h1 className="text-xl font-display font-medium">{account.accountNumber}</h1>
            <Badge variant={account.status === 'ACTIVE' ? 'default' : 'secondary'} className={account.status === 'ACTIVE' ? 'bg-green-100 text-green-800 hover:bg-green-100 dark:bg-green-900/30 dark:text-green-400' : ''}>
              {account.status}
            </Badge>
          </div>
        </div>
      </div>

      <div className="flex flex-col items-center justify-center space-y-2 py-8">
        <div className="text-4xl sm:text-5xl font-mono font-medium tracking-tight">
          <AnimatedBalance amount={account.balance} currency={account.currency} />
        </div>
        <div className="text-muted-foreground">Available balance</div>
      </div>

      {isSuspended && (
        <Alert variant="destructive" className="mb-6">
          <AlertCircle className="h-4 w-4" />
          <AlertTitle>Account Suspended</AlertTitle>
          <AlertDescription>
            This account has been suspended. You cannot perform any transactions.
          </AlertDescription>
        </Alert>
      )}

      <div className="flex justify-center gap-4">
        <Button 
          variant="outline" 
          className="rounded-pill flex-1 sm:flex-none sm:w-32"
          asChild
          disabled={isSuspended}
        >
          {isSuspended ? (
            <span className="opacity-50 cursor-not-allowed">
              <ArrowDownToLine className="mr-2 h-4 w-4" /> Deposit
            </span>
          ) : (
            <Link href={`/deposit/${account.accountId}`}>
              <ArrowDownToLine className="mr-2 h-4 w-4" /> Deposit
            </Link>
          )}
        </Button>
        <Button 
          variant="outline" 
          className="rounded-pill flex-1 sm:flex-none sm:w-32"
          asChild
          disabled={isSuspended}
        >
          {isSuspended ? (
            <span className="opacity-50 cursor-not-allowed">
              <ArrowUpFromLine className="mr-2 h-4 w-4" /> Withdraw
            </span>
          ) : (
            <Link href={`/withdraw/${account.accountId}`}>
              <ArrowUpFromLine className="mr-2 h-4 w-4" /> Withdraw
            </Link>
          )}
        </Button>
        <Button 
          variant="default" 
          className="rounded-pill flex-1 sm:flex-none sm:w-32"
          asChild
          disabled={isSuspended}
        >
          {isSuspended ? (
            <span className="opacity-50 cursor-not-allowed">
              <ArrowRightLeft className="mr-2 h-4 w-4" /> Transfer
            </span>
          ) : (
            <Link href={`/transfer?from=${account.accountId}`}>
              <ArrowRightLeft className="mr-2 h-4 w-4" /> Transfer
            </Link>
          )}
        </Button>
      </div>

      <div className="pt-8">
        <h2 className="text-xl font-display mb-6">Transactions</h2>
        <TransactionsTable accountId={accountId} />
      </div>
    </div>
  )
}
