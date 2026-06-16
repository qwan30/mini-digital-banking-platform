"use client"

import Link from "next/link"
import { ArrowRightLeft, Plus, Wallet } from "lucide-react"

import { useAccounts } from "@/hooks/useAccounts"
import { useAuthStore } from "@/store/auth.store"
import { formatCurrency } from "@/lib/currency"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { AnimatedBalance } from "@/components/ui/animated-balance"
import { Skeleton } from "@/components/ui/skeleton"

const accountTypeLabels = {
  CHECKING: "Checking Account",
  SAVINGS: "Savings Account",
  CURRENT: "Current Account",
}

export default function DashboardPage() {
  const { user } = useAuthStore()
  const { data: accounts, isLoading, isError } = useAccounts()

  const totalBalance = accounts?.reduce((sum, account) => sum + account.balance, 0) || 0
  const currency = accounts?.[0]?.currency || "VND"

  const currentDate = new Intl.DateTimeFormat("en-US", {
    weekday: "long",
    year: "numeric",
    month: "long",
    day: "numeric",
  }).format(new Date())

  return (
    <div className="space-y-8">
      {/* Header section */}
      <div className="flex flex-col gap-1">
        <h1 className="text-3xl font-bold tracking-tight font-display">
          Good morning, {user?.fullName?.split(' ')[0] || "User"} 👋
        </h1>
        <p className="text-muted-foreground">{currentDate}</p>
      </div>

      {/* Total Balance Card */}
      <Card className="bg-primary text-primary-foreground border-none shadow-xl overflow-hidden relative">
        <div className="absolute top-0 right-0 p-32 bg-white/5 rounded-full blur-3xl -mr-16 -mt-16 pointer-events-none" />
        <CardHeader className="pb-2">
          <CardTitle className="text-primary-foreground/80 text-sm font-medium">Total Balance</CardTitle>
        </CardHeader>
        <CardContent>
          {isLoading ? (
            <Skeleton className="h-12 w-48 bg-primary-foreground/20" />
          ) : (
            <div className="text-4xl font-bold font-display tracking-tight">
              <AnimatedBalance value={totalBalance} currency={currency} />
            </div>
          )}
          
          <div className="flex gap-3 mt-8">
            <Button variant="secondary" className="bg-white/20 hover:bg-white/30 text-white border-none rounded-full" asChild>
              <Link href="/transfer">
                <ArrowRightLeft className="mr-2 h-4 w-4" />
                Transfer
              </Link>
            </Button>
            <Button variant="secondary" className="bg-white/20 hover:bg-white/30 text-white border-none rounded-full" disabled>
              <Plus className="mr-2 h-4 w-4" />
              Deposit
            </Button>
          </div>
        </CardContent>
      </Card>

      {/* My Accounts */}
      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-xl font-bold tracking-tight">My Accounts</h2>
        </div>

        {isLoading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <Skeleton className="h-32 rounded-3xl" />
            <Skeleton className="h-32 rounded-3xl" />
          </div>
        ) : isError ? (
          <div className="p-6 text-center border rounded-3xl bg-destructive/5 text-destructive">
            <p>Failed to load accounts. Please try again.</p>
          </div>
        ) : accounts && accounts.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {accounts.map((account) => (
              <Card key={account.accountId} className="rounded-3xl hover:border-primary/50 transition-colors">
                <CardContent className="p-6 flex flex-col gap-4">
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-3">
                      <div className="w-10 h-10 rounded-full bg-secondary flex items-center justify-center text-primary">
                        <Wallet className="h-5 w-5" />
                      </div>
                      <div>
                        <p className="font-medium">{accountTypeLabels[account.accountType]}</p>
                        <p className="text-xs text-muted-foreground font-mono">{account.accountNumber.replace(/(\d{4})/g, '$1 ').trim()}</p>
                      </div>
                    </div>
                  </div>
                  <div>
                    <p className="text-2xl font-bold tracking-tight">
                      {formatCurrency(account.balance, account.currency)}
                    </p>
                    <p className="text-sm text-success-600 font-medium">Active</p>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        ) : (
          <div className="p-8 text-center border border-dashed rounded-3xl bg-muted/30">
            <p className="text-muted-foreground mb-4">You don&apos;t have any accounts yet.</p>
            <Button>Open an Account</Button>
          </div>
        )}
      </div>
    </div>
  )
}
