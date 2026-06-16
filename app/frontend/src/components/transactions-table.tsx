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
    accessorKey: 'description',
    header: 'Reference',
    cell: ({ row }) => <span className="text-sm truncate max-w-[150px] inline-block">{row.original.description || '-'}</span>
  },
  {
    accessorKey: 'amount',
    header: 'Amount',
    cell: ({ row }) => {
      const tx = row.original
      return (
        <span className={`font-mono font-medium ${getAmountColor(tx.type)}`}>
          {getAmountSign(tx.type)}{formatAmount(tx.amount, tx.currency ?? 'VND')}
        </span>
      )
    }
  },
  {
    accessorKey: 'balanceAfter',
    header: 'Balance',
    cell: ({ row }) => {
      const tx = row.original
      return <span className="font-mono text-muted-foreground">{formatAmount(tx.balanceAfter, tx.currency ?? 'VND')}</span>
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
  const [typeFilter, setTypeFilter] = useState<TransactionType | 'ALL'>('ALL')
  const [selectedTx, setSelectedTx] = useState<Transaction | null>(null)

  const { data, isLoading, isError } = useTransactionHistory(accountId, {
    type: typeFilter === 'ALL' ? undefined : typeFilter,
  })

  // eslint-disable-next-line react-hooks/incompatible-library
  const table = useReactTable({
    data: data?.data ?? [],
    columns,
    state: {
      sorting,
    },
    onSortingChange: setSorting,
    getCoreRowModel: getCoreRowModel(),
    getSortedRowModel: getSortedRowModel(),
  })

  return (
    <div className="space-y-4">
      <div className="flex justify-between items-center">
        <Select
          value={typeFilter}
          onValueChange={(value) => setTypeFilter((value ?? 'ALL') as TransactionType | 'ALL')}
        >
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
          {data?.data.length
            ? `Total ${data.data.length} transactions`
            : 'No transactions'}
        </div>
      </div>

      <TransactionDetail transaction={selectedTx} onClose={() => setSelectedTx(null)} />
    </div>
  )
}
