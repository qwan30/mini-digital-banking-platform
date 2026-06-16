'use client'

import React from 'react'
import Link from 'next/link'
import { ArrowDownToLine, ArrowRightLeft, ArrowUpFromLine } from 'lucide-react'
import { AnimatedBalance } from '@/components/animated-balance'
import { Card, CardContent, CardFooter, CardHeader } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import type { AccountResponse } from '@/api/account.api'

interface AccountCardProps {
  account: AccountResponse
}

export function AccountCard({ account }: AccountCardProps) {
  const isSuspended = account.status === 'FROZEN'

  return (
    <Card className="border-l-4 border-l-primary hover:shadow-md transition-shadow">
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <Link href={`/accounts/${account.accountId}`} className="font-mono text-sm font-medium hover:underline">
          {account.accountNumber}
        </Link>
        <Badge 
          variant={account.status === 'ACTIVE' ? 'default' : 'secondary'} 
          className={account.status === 'ACTIVE' ? 'bg-green-100 text-green-800 hover:bg-green-100 dark:bg-green-900/30 dark:text-green-400' : ''}
        >
          {account.status}
        </Badge>
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-mono font-bold mt-2">
          <AnimatedBalance amount={account.balance} currency={account.currency} />
        </div>
        <Badge data-testid="account-type-badge" variant="outline" className="mt-2">
          {account.accountType}
        </Badge>
      </CardContent>
      <CardFooter className="flex justify-between gap-2 pt-4">
        <Button 
          variant="outline" 
          size="sm" 
          className="rounded-pill flex-1 text-xs px-0"
          asChild
          disabled={isSuspended}
        >
          {isSuspended ? (
            <span className="opacity-50 cursor-not-allowed">
              <ArrowDownToLine className="mr-1 h-3 w-3" /> Deposit
            </span>
          ) : (
            <Link href={`/deposit/${account.accountId}`}>
              <ArrowDownToLine className="mr-1 h-3 w-3" /> Deposit
            </Link>
          )}
        </Button>
        <Button 
          variant="outline" 
          size="sm" 
          className="rounded-pill flex-1 text-xs px-0"
          asChild
          disabled={isSuspended}
        >
          {isSuspended ? (
            <span className="opacity-50 cursor-not-allowed">
              <ArrowUpFromLine className="mr-1 h-3 w-3" /> Withdraw
            </span>
          ) : (
            <Link href={`/withdraw/${account.accountId}`}>
              <ArrowUpFromLine className="mr-1 h-3 w-3" /> Withdraw
            </Link>
          )}
        </Button>
        <Button 
          variant="default" 
          size="sm" 
          className="rounded-pill flex-1 text-xs px-0"
          asChild
          disabled={isSuspended}
        >
          {isSuspended ? (
            <span className="opacity-50 cursor-not-allowed">
              <ArrowRightLeft className="mr-1 h-3 w-3" /> Transfer
            </span>
          ) : (
            <Link href={`/transfer?from=${account.accountId}`}>
              <ArrowRightLeft className="mr-1 h-3 w-3" /> Transfer
            </Link>
          )}
        </Button>
      </CardFooter>
    </Card>
  )
}
