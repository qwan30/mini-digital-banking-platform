# SCR-04 — Account Detail (`/accounts/[accountId]`)

## Layout

```
← Back   ACC-9A2C4D1E   [ACTIVE badge]

  1,500,000                    ← AnimatedBalance, font-mono text-4xl bold
  VND · Available balance

  [Deposit]  [Withdraw]  [Transfer]

──────────────────────────────────────
Filter bar:
  <Select> Type ▾   <DatePickerWithRange>  [Clear filters]

──────────────────────────────────────
TanStack Table:
  Type ↕  |  Reference  |  Amount ↕  |  Balance after  |  Date ↕

  ↙ Credit    Dinner split   +100,000    1,500,000    May 1 10:20
  ↗ Debit     ATM            −200,000    1,400,000    May 1 09:00
  ...

──────────────────────────────────────
Pagination: [← Prev]  Page 1 of 3  [Next →]
```

## shadcn/ui + TanStack Table Integration

```typescript
// Full table with shadcn/ui Table components as TanStack render layer
function TransactionsTable({ accountId }: { accountId: string }) {
  const [sorting,       setSorting]       = useState<SortingState>([])
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([])
  const [pagination,    setPagination]    = useState({ pageIndex: 0, pageSize: 20 })

  const { data, isLoading } = useTransactionHistory(accountId, {
    page: pagination.pageIndex,
    size: pagination.pageSize,
    type: columnFilters.find(f => f.id === 'type')?.value as string,
  })

  const table = useReactTable({
    data:            data?.data ?? [],
    columns,
    state:           { sorting, columnFilters, pagination },
    onSortingChange: setSorting,
    onColumnFiltersChange: setColumnFilters,
    onPaginationChange:    setPagination,
    getCoreRowModel:       getCoreRowModel(),
    getSortedRowModel:     getSortedRowModel(),
    getFilteredRowModel:   getFilteredRowModel(),
    manualPagination:      false,  // Phase 1 list envelope; no server total counts
  })

  if (isLoading) return <TransactionTableSkeleton />

  return (
    <div>
      {/* Filter bar */}
      <div className="flex gap-2 mb-4">
        <Select onValueChange={v =>
          setColumnFilters(v === 'ALL' ? [] : [{ id: 'type', value: v }])
        }>
          <SelectTrigger className="w-40"><SelectValue placeholder="All types" /></SelectTrigger>
          <SelectContent>
            <SelectItem value="ALL">All</SelectItem>
            <SelectItem value="DEPOSIT">Deposit</SelectItem>
            <SelectItem value="WITHDRAW">Withdraw</SelectItem>
            <SelectItem value="TRANSFER_CREDIT">Transfer in</SelectItem>
            <SelectItem value="TRANSFER_DEBIT">Transfer out</SelectItem>
          </SelectContent>
        </Select>
      </div>

      {/* shadcn/ui Table wrapping TanStack */}
      <Table>
        <TableHeader>
          {table.getHeaderGroups().map(hg => (
            <TableRow key={hg.id}>
              {hg.headers.map(h => (
                <TableHead key={h.id}>
                  {flexRender(h.column.columnDef.header, h.getContext())}
                </TableHead>
              ))}
            </TableRow>
          ))}
        </TableHeader>
        <TableBody>
          {table.getRowModel().rows.map(row => (
            <TableRow
              key={row.id}
              className="cursor-pointer hover:bg-muted/50"
              onClick={() => setSelectedTx(row.original)}
            >
              {row.getVisibleCells().map(cell => (
                <TableCell key={cell.id}>
                  {flexRender(cell.column.columnDef.cell, cell.getContext())}
                </TableCell>
              ))}
            </TableRow>
          ))}
        </TableBody>
      </Table>

      {/* Pagination */}
      <div className="flex justify-between items-center mt-4">
        <p className="text-sm text-muted-foreground">
          Showing immutable ledger entries newest first
        </p>
        <div className="flex gap-2">
          <Button variant="outline" size="sm"
            disabled={!table.getCanPreviousPage()}
            onClick={() => table.previousPage()}>← Prev</Button>
          <Button variant="outline" size="sm"
            disabled={!table.getCanNextPage()}
            onClick={() => table.nextPage()}>Next →</Button>
        </div>
      </div>
    </div>
  )
}
```

## Transaction Detail Sheet

```typescript
<Sheet open={!!selectedTx} onOpenChange={() => setSelectedTx(null)}>
  <SheetContent side="bottom" className="rounded-t-xl">
    <SheetHeader>
      <SheetTitle>{txTypeLabel[selectedTx?.type]}</SheetTitle>
    </SheetHeader>
    <div className="space-y-3 mt-4">
      {[
        ['Amount',      formatAmountWithSign(selectedTx?.amount, selectedTx?.type)],
        ['Reference',   selectedTx?.reference ?? '—'],
        ['Date',        formatDate(selectedTx?.createdAt)],
        ['Balance after', formatAmount(selectedTx?.balanceAfter)],
        ['Transaction ID', selectedTx?.transactionId],
      ].map(([label, value]) => (
        <div key={label} className="flex justify-between border-b pb-2 last:border-0">
          <span className="text-sm text-muted-foreground">{label}</span>
          <span className={cn('text-sm font-medium',
            label === 'Transaction ID' && 'font-mono text-xs'
          )}>{value}</span>
        </div>
      ))}
    </div>
  </SheetContent>
</Sheet>
```

---
