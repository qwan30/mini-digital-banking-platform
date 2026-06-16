'use client'

import React, { useState } from 'react'
import { useRouter } from 'next/navigation'
import Link from 'next/link'
import { ArrowLeft, Loader2 } from 'lucide-react'
import { toast } from 'sonner'
import { useCreateAccount } from '@/hooks/useAccounts'
import { AccountType } from '@/api/account.api'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from '@/components/ui/card'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Label } from '@/components/ui/label'

export default function CreateAccountPage() {
  const router = useRouter()
  const { mutate: createAccount, isPending } = useCreateAccount()
  const [type, setType] = useState<AccountType>('CHECKING')
  const [currency, setCurrency] = useState<'VND'>('VND')

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    createAccount(
      { accountType: type, currency },
      {
        onSuccess: () => {
          toast.success('Account created successfully')
          router.push('/accounts')
        },
        onError: () => {
          toast.error('Failed to create account. Please try again.')
        }
      }
    )
  }

  return (
    <div className="max-w-md mx-auto space-y-6 pt-8">
      <div className="flex items-center space-x-4">
        <Button variant="ghost" size="icon" asChild className="rounded-full shrink-0">
          <Link href="/accounts">
            <ArrowLeft className="h-5 w-5" />
          </Link>
        </Button>
        <h1 className="text-2xl font-display font-medium">Open New Account</h1>
      </div>

      <Card>
        <form onSubmit={handleSubmit}>
          <CardHeader>
            <CardTitle>Account Details</CardTitle>
            <CardDescription>Choose the type and currency for your new account.</CardDescription>
          </CardHeader>
          <CardContent className="space-y-6">
            <div className="space-y-2">
              <Label htmlFor="type">Account Type</Label>
              <Select value={type} onValueChange={(v) => setType(v as AccountType)}>
                <SelectTrigger id="type">
                  <SelectValue placeholder="Select type" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="CHECKING">Checking Account</SelectItem>
                  <SelectItem value="SAVINGS">Savings Account</SelectItem>
                  <SelectItem value="CURRENT">Current Account</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div className="space-y-2">
              <Label htmlFor="currency">Currency</Label>
              <Select value={currency} onValueChange={(v) => setCurrency(v as 'VND')}>
                <SelectTrigger id="currency">
                  <SelectValue placeholder="Select currency" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="VND">VND - Vietnamese Dong</SelectItem>
                </SelectContent>
              </Select>
              <p className="text-sm text-muted-foreground">Only VND is currently supported for new accounts.</p>
            </div>
          </CardContent>
          <CardFooter>
            <Button 
              type="submit" 
              className="w-full rounded-pill" 
              disabled={isPending || currency !== 'VND'}
            >
              {isPending && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
              Create Account
            </Button>
          </CardFooter>
        </form>
      </Card>
    </div>
  )
}
