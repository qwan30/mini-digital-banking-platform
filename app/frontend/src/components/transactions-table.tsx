'use client'

import React, { useState } from 'react'
import {
  useReactTable,
  getCoreRowModel,
  flexRender,
  ColumnDef,
  SortingState,
  getSortedRowModel,
} from '@tanstack/react-table'
import { Transaction, TransactionType } from '@/types/transaction.types'
import { useTransactionHistory } from '@/hooks/useTransactions'
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table'
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { formatAmount, formatDate } from '@/lib/format'
import { TransactionDetail } from './transaction-detail'

interface TransactionsTableProps {
  accountId: string
}

const getTxTypeLabel = (type: string) => {
  switch (type) {
    case 'DEPOSIT': return 'Deposit'
    case 'WITHDRAW': return 'Withdraw'
    case 'TRANSFER_CREDIT': return 'Transfer In'
    case 'TRANSFER_DEBIT': return 'Transfer Out'
    default: return type
  }
}

const getAmountColor = (type: string) => {
  if (type === 'DEPOSIT' || type === 'TRANSFER_CREDIT') return 'text-green-600 dark:text-green-400'
  return 'text-foreground'
}

const getAmountSign = (type: string) => {
  if (type === 'DEPOSIT' || type === 'TRANSFER_CREDIT') return '+'
  if (type === 'WITHDRAW' || type === 'TRANSFER_DEBIT') return '−'
  return ''
}

const columns: ColumnDef<Transaction>[] = [
  {
    accessorKey: 'type',
    header: 'Type',
    cell: ({ row }) => {
      const type = row.original.type
      return (
        <Badge variant="outline" className="font-normal text-xs">
          {getTxTypeLabel(type)}
        </Badge>
      )
    }
  },
  {
    accessorKey: 'reference',
    header: 'Reference',
    cell: ({ row }) => <span className="text-sm truncate max-w-[150px] inline-block">{row.original.reference || '-'}</span>
  },
  {
    accessorKey: 'amount',
    header: 'Amount',
    cell: ({ row }) => {
      const tx = row.original
      return (
        <span className={`font-mono font-medium ${getAmountColor(tx.type)}`}>
          {getAmountSign(tx.type)}{formatAmount(tx.amount, tx.currency)}
        </span>
      )
    }
  },
  {
    accessorKey: 'balanceAfter',
    header: 'Balance',
    cell: ({ row }) => {
      const tx = row.original
      return <span className="font-mono text-muted-foreground">{formatAmount(tx.balanceAfter, tx.currency)}</span>
    }
  },
  {
    accessorKey: 'createdAt',
    header: 'Date',
    cell: ({ row }) => <span className="text-sm text-muted-foreground">{formatDate(row.original.createdAt)}</span>
  }
]

export function TransactionsTable({ accountId }: TransactionsTableProps) {
  const [sorting, setSorting] = useState<SortingState>([])
  const [typeFilter, setTypeFilter] = useState<string>('ALL')
  const [pagination, setPagination] = useState({ pageIndex: 0, pageSize: 20 })
  const [selectedTx, setSelectedTx] = useState<Transaction | null>(null)

  const { data, isLoading, isError } = useTransactionHistory(accountId, {
    page: pagination.pageIndex,
    size: pagination.pageSize,
    type: typeFilter === 'ALL' ? undefined : typeFilter,
  })

  const table = useReactTable({
    data: data?.data ?? [],
    columns,
    state: {
      sorting,
      pagination,
    },
    onSortingChange: setSorting,
    onPaginationChange: setPagination,
    getCoreRowModel: getCoreRowModel(),
    getSortedRowModel: getSortedRowModel(),
    manualPagination: true,
    pageCount: data?.pagination.totalPages ?? -1,
  })

  return (
    <div className="space-y-4">
      <div className="flex justify-between items-center">
        <Select value={typeFilter} onValueChange={(val) => { setTypeFilter(val); setPagination({ pageIndex: 0, pageSize: 20 }) }}>
          <SelectTrigger className="w-[180px]">
            <SelectValue placeholder="All types" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="ALL">All Types</SelectItem>
            <SelectItem value="DEPOSIT">Deposit</SelectItem>
            <SelectItem value="WITHDRAW">Withdraw</SelectItem>
            <SelectItem value="TRANSFER_CREDIT">Transfer In</SelectItem>
            <SelectItem value="TRANSFER_DEBIT">Transfer Out</SelectItem>
          </SelectContent>
        </Select>
      </div>

      <div className="rounded-xl border bg-card">
        <Table>
          <TableHeader>
            {table.getHeaderGroups().map((headerGroup) => (
              <TableRow key={headerGroup.id}>
                {headerGroup.headers.map((header) => (
                  <TableHead key={header.id}>
                    {header.isPlaceholder
                      ? null
                      : flexRender(
                          header.column.columnDef.header,
                          header.getContext()
                        )}
                  </TableHead>
                ))}
              </TableRow>
            ))}
          </TableHeader>
          <TableBody>
            {isLoading ? (
              <TableRow>
                <TableCell colSpan={columns.length} className="h-24 text-center">
                  Loading transactions...
                </TableCell>
              </TableRow>
            ) : isError ? (
              <TableRow>
                <TableCell colSpan={columns.length} className="h-24 text-center text-destructive">
                  Failed to load transactions
                </TableCell>
              </TableRow>
            ) : table.getRowModel().rows?.length ? (
              table.getRowModel().rows.map((row) => (
                <TableRow
                  key={row.id}
                  data-state={row.getIsSelected() && "selected"}
                  className="cursor-pointer"
                  onClick={() => setSelectedTx(row.original)}
                >
                  {row.getVisibleCells().map((cell) => (
                    <TableCell key={cell.id}>
                      {flexRender(cell.column.columnDef.cell, cell.getContext())}
                    </TableCell>
                  ))}
                </TableRow>
              ))
            ) : (
              <TableRow>
                <TableCell colSpan={columns.length} className="h-24 text-center">
                  No transactions found.
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </div>

      <div className="flex items-center justify-between px-2">
        <div className="text-sm text-muted-foreground">
          {data?.pagination.totalElements 
            ? `Total ${data.pagination.totalElements} transactions` 
            : 'No transactions'}
        </div>
        <div className="flex items-center space-x-2">
          <Button
            variant="outline"
            size="sm"
            onClick={() => table.previousPage()}
            disabled={!table.getCanPreviousPage()}
          >
            Previous
          </Button>
          <div className="text-sm font-medium">
            Page {table.getState().pagination.pageIndex + 1} of {table.getPageCount() === -1 ? 1 : table.getPageCount()}
          </div>
          <Button
            variant="outline"
            size="sm"
            onClick={() => table.nextPage()}
            disabled={!table.getCanNextPage()}
          >
            Next
          </Button>
        </div>
      </div>

      <TransactionDetail transaction={selectedTx} onClose={() => setSelectedTx(null)} />
    </div>
  )
}
