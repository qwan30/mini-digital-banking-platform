# 7. Component Library

## 7.1 Account Card

```typescript
import { Card, CardContent, CardHeader } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'

export function AccountCard({ account }: { account: Account }) {
  return (
    <Card className="border-l-4 border-l-primary">
      <CardHeader className="pb-2 flex-row justify-between items-center">
        <span className="font-mono text-xs text-muted-foreground">
          {account.accountNumber}
        </span>
        <Badge variant={account.status === 'ACTIVE' ? 'default' : 'secondary'}>
          {account.status}
        </Badge>
      </CardHeader>
      <CardContent>
        <div className="font-mono text-3xl font-bold tracking-tight mb-1">
          {formatAmount(account.balance)}
        </div>
        <p className="text-xs text-muted-foreground mb-4">
          {account.currency} · Available balance
        </p>
        <div className="flex gap-2">
          <Button size="sm">Deposit</Button>
          <Button size="sm" variant="outline">Withdraw</Button>
          <Button size="sm" variant="outline">Transfer</Button>
        </div>
      </CardContent>
    </Card>
  )
}
```

## 7.2 Form Field (React Hook Form + shadcn/ui)

```typescript
// Standard pattern — used in ALL forms
<FormField
  control={form.control}
  name="amount"
  render={({ field }) => (
    <FormItem>
      <FormLabel>Amount (VND)</FormLabel>
      <FormControl>
        <Input
          {...field}
          placeholder="0"
          className="font-mono text-right"
          inputMode="numeric"
        />
      </FormControl>
      <FormDescription>
        Available: {formatAmount(account.balance)}
      </FormDescription>
      <FormMessage />  {/* Zod error auto-displayed here */}
    </FormItem>
  )}
/>
```

## 7.3 TanStack Table (Transaction History)

```typescript
import {
  useReactTable, getCoreRowModel, getSortedRowModel,
  getFilteredRowModel, getPaginationRowModel,
  type ColumnDef,
} from '@tanstack/react-table'

const columns: ColumnDef<Transaction>[] = [
  {
    accessorKey: 'type',
    header: 'Type',
    cell: ({ row }) => <TransactionTypeBadge type={row.original.type} />,
    filterFn: 'equals',
  },
  {
    accessorKey: 'amount',
    header: ({ column }) => (
      <Button variant="ghost" size="sm" onClick={() => column.toggleSorting()}>
        Amount <ArrowUpDown className="ml-1 h-3 w-3" />
      </Button>
    ),
    cell: ({ row }) => (
      <AmountCell amount={row.original.amount} type={row.original.type} />
    ),
    sortingFn: (a, b) =>
      parseFloat(a.original.amount) - parseFloat(b.original.amount),
  },
  {
    accessorKey: 'balanceAfter',
    header: 'Balance after',
    cell: ({ row }) => (
      <span className="font-mono text-xs text-muted-foreground">
        {formatAmount(row.original.balanceAfter)}
      </span>
    ),
  },
  {
    accessorKey: 'createdAt',
    header: ({ column }) => (
      <Button variant="ghost" size="sm" onClick={() => column.toggleSorting()}>
        Date <ArrowUpDown className="ml-1 h-3 w-3" />
      </Button>
    ),
    cell: ({ row }) => formatDate(row.original.createdAt),
    sortingFn: 'datetime',
  },
]
```

## 7.4 Skeleton Loading

```typescript
function DashboardSkeleton() {
  return (
    <div className="space-y-4">
      <Skeleton className="h-32 w-full rounded-lg" />
      <div className="grid grid-cols-2 gap-4">
        <Skeleton className="h-28 rounded-lg" />
        <Skeleton className="h-28 rounded-lg" />
      </div>
      {[...Array(5)].map((_, i) => (
        <div key={i} className="flex items-center gap-3">
          <Skeleton className="h-8 w-8 rounded-full" />
          <div className="flex-1 space-y-1">
            <Skeleton className="h-3 w-40" />
            <Skeleton className="h-2 w-24" />
          </div>
          <Skeleton className="h-3 w-20" />
        </div>
      ))}
    </div>
  )
}
```

## 7.5 Alert Variants

```typescript
// API error
<Alert variant="destructive">
  <AlertCircle className="h-4 w-4" />
  <AlertTitle>Transfer failed</AlertTitle>
  <AlertDescription>{getUserMessage(errorCode)}</AlertDescription>
</Alert>

// Suspended account
<Alert className="border-warning-600/30 bg-warning-50 text-warning-700">
  <TriangleAlert className="h-4 w-4" />
  <AlertTitle>Account suspended</AlertTitle>
  <AlertDescription>Transactions disabled on this account.</AlertDescription>
</Alert>
```

---
