'use client'

import React from 'react'
import Link from 'next/link'
import { Plus } from 'lucide-react'
import { useAccounts } from '@/hooks/useAccounts'
import { AccountCard } from '@/components/account-card'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'

export default function AccountsPage() {
  const { data: accounts, isLoading } = useAccounts()

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-display font-medium">Your Accounts</h1>
        <Button variant="default" className="rounded-pill" asChild>
          <Link href="/accounts/new">
            <Plus className="mr-2 h-4 w-4" /> New Account
          </Link>
        </Button>
      </div>

      {isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <Skeleton className="h-48 w-full" />
          <Skeleton className="h-48 w-full" />
        </div>
      ) : accounts && accounts.length > 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {accounts.map((account) => (
            <AccountCard key={account.accountId} account={account} />
          ))}
        </div>
      ) : (
        <div className="text-center py-12 border rounded-lg bg-muted/20">
          <h2 className="text-xl font-medium mb-2">No accounts found</h2>
          <p className="text-muted-foreground mb-6">Open your first account to start managing your finances.</p>
          <Button variant="default" className="rounded-pill" asChild>
            <Link href="/accounts/new">
              Create an Account
            </Link>
          </Button>
        </div>
      )}
    </div>
  )
}
