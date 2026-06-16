'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { useForm, useWatch } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { motion, AnimatePresence } from 'motion/react';
import { CheckCircle, AlertCircle, ArrowLeft, ArrowRight } from 'lucide-react';
import { toast } from 'sonner';

import { transferSchema, TransferFormData } from '@/lib/schemas/transfer.schema';
import type { TransferResponse } from '@/api/transaction.api';
import { useTransfer } from '@/hooks/useTransfer';
import { useAccounts } from '@/hooks/useAccounts';
import { formatAmount, formatDate } from '@/lib/format';
import { parseApiError, getUserMessage } from '@/lib/error-messages';

import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert';
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage, FormDescription } from '@/components/ui/form';

type TransferStep = 'input' | 'review' | 'result';
type TransferResultState =
  | { status: 'success'; data: TransferResponse }
  | { status: 'error'; error: unknown };

export function TransferForm() {
  const router = useRouter();
  const [step, setStep] = useState<TransferStep>('input');
  const [resultState, setResultState] = useState<TransferResultState | null>(null);

  const { data: accounts, isLoading: isLoadingAccounts } = useAccounts();
  const transferMutation = useTransfer();

  const form = useForm<TransferFormData>({
    resolver: zodResolver(transferSchema),
    defaultValues: {
      fromAccountId: '',
      toAccountId: '',
      amount: '',
      reference: '',
    },
    mode: 'onChange',
  });

  const fromAccountId = useWatch({ control: form.control, name: 'fromAccountId' });
  const amountValue = useWatch({ control: form.control, name: 'amount' });
  const selectedFromAccount = accounts?.find(a => a.accountId === fromAccountId);
  
  // Real-time balance check
  const amountNum = amountValue ? parseFloat(amountValue.replace(/,/g, '')) : 0;
  const isOverBalance = selectedFromAccount && amountNum > selectedFromAccount.balance;

  const onReview = () => {
    form.trigger().then((isValid) => {
      if (isValid && !isOverBalance) {
        setStep('review');
      }
    });
  };

  const onConfirm = () => {
    const data = form.getValues();
    transferMutation.mutate(
      {
        fromAccountId: data.fromAccountId,
        toAccountId: data.toAccountId,
        amount: parseFloat(data.amount.replace(/,/g, '')),
      },
      {
        onSuccess: (res) => {
          setResultState({ status: 'success', data: res.data });
          setStep('result');
        },
        onError: (err) => {
          setResultState({ status: 'error', error: err });
          setStep('result');
          const parsed = parseApiError(err);
          if (parsed.code === 'VALIDATION_ERROR') {
            parsed.details?.forEach(detail => {
              form.setError(detail.field as keyof TransferFormData, { message: detail.message });
            });
          }
        },
      }
    );
  };

  const handleQuickAmount = (val: string) => {
    form.setValue('amount', val, { shouldValidate: true, shouldDirty: true });
  };

  const renderInputStep = () => (
    <motion.div
      initial={{ opacity: 0, x: -20 }}
      animate={{ opacity: 1, x: 0 }}
      exit={{ opacity: 0, x: -20 }}
      className="space-y-6"
    >
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-2xl font-bold">Send money</h2>
        <div className="flex gap-1 text-primary">
          <span className="text-xs">●</span>
          <span className="text-xs text-muted-foreground">○</span>
          <span className="text-xs text-muted-foreground">○</span>
        </div>
      </div>

      <FormField
        control={form.control}
        name="fromAccountId"
        render={({ field }) => (
          <FormItem>
            <FormLabel>From account</FormLabel>
            <Select onValueChange={field.onChange} defaultValue={field.value} value={field.value}>
              <FormControl>
                <SelectTrigger>
                  <SelectValue placeholder={isLoadingAccounts ? "Loading accounts..." : "Select account"} />
                </SelectTrigger>
              </FormControl>
              <SelectContent>
                {accounts?.map(acc => (
                  <SelectItem key={acc.accountId} value={acc.accountId}>
                    {acc.accountNumber} · {formatAmount(acc.balance.toString(), acc.currency)}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            <FormMessage />
          </FormItem>
        )}
      />

      <FormField
        control={form.control}
        name="toAccountId"
        render={({ field }) => (
          <FormItem>
            <FormLabel>To account number</FormLabel>
            <FormControl>
              <Input placeholder="ACC-XXXXXXXX" className="font-mono" {...field} />
            </FormControl>
            <FormDescription>Enter the recipient account number</FormDescription>
            <FormMessage />
          </FormItem>
        )}
      />

      <FormField
        control={form.control}
        name="amount"
        render={({ field }) => (
          <FormItem>
            <FormLabel>Amount (VND)</FormLabel>
            <FormControl>
              <Input 
                {...field} 
                className="font-mono text-right text-lg" 
                inputMode="numeric"
                onChange={(e) => {
                  // Basic formatting: remove non-digits, add commas.
                  // For a real app, a proper number mask is better.
                  const raw = e.target.value.replace(/[^0-9]/g, '');
                  if (raw) {
                    const formatted = new Intl.NumberFormat('en-US').format(parseInt(raw, 10));
                    field.onChange(formatted);
                  } else {
                    field.onChange('');
                  }
                }}
              />
            </FormControl>
            <div className="flex justify-between mt-1">
              <span className="text-xs text-muted-foreground">
                Available: {selectedFromAccount ? formatAmount(selectedFromAccount.balance.toString(), selectedFromAccount.currency) : '0 VND'}
              </span>
              {isOverBalance && (
                <span className="text-xs text-danger-500 font-medium">⚠ Exceeds balance</span>
              )}
            </div>
            
            <div className="flex gap-2 mt-2">
              {['100,000', '500,000', '1,000,000', '5,000,000'].map(val => (
                <Button 
                  key={val} 
                  type="button" 
                  variant="outline" 
                  size="sm" 
                  className="rounded-full text-xs"
                  onClick={() => handleQuickAmount(val)}
                >
                  {val === '100,000' ? '100K' : val === '500,000' ? '500K' : val === '1,000,000' ? '1M' : '5M'}
                </Button>
              ))}
            </div>
            <FormMessage />
          </FormItem>
        )}
      />

      <FormField
        control={form.control}
        name="reference"
        render={({ field }) => (
          <FormItem>
            <FormLabel>Reference (optional)</FormLabel>
            <FormControl>
              <Textarea placeholder="What is this for?" maxLength={255} className="resize-none" {...field} />
            </FormControl>
            <div className="text-right text-xs text-muted-foreground">
              {(field.value?.length || 0)}/255
            </div>
            <FormMessage />
          </FormItem>
        )}
      />

      <Button 
        type="button" 
        size="lg" 
        className="w-full" 
        onClick={onReview}
        disabled={Boolean(isOverBalance)}
      >
        Review <ArrowRight className="ml-2 h-4 w-4" />
      </Button>
    </motion.div>
  );

  const renderReviewStep = () => {
    const data = form.getValues();
    const fromAcc = accounts?.find(a => a.accountId === data.fromAccountId);
    const amountVal = parseFloat(data.amount.replace(/,/g, ''));
    const balanceAfter = fromAcc ? fromAcc.balance - amountVal : 0;

    return (
      <motion.div
        initial={{ opacity: 0, x: 20 }}
        animate={{ opacity: 1, x: 0 }}
        exit={{ opacity: 0, x: 20 }}
        className="space-y-6"
      >
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-2xl font-bold">Review transfer</h2>
          <div className="flex gap-1 text-primary">
            <span className="text-xs text-muted-foreground">○</span>
            <span className="text-xs">●</span>
            <span className="text-xs text-muted-foreground">○</span>
          </div>
        </div>

        <Card>
          <CardHeader className="text-center pb-2">
            <CardTitle className="text-sm text-muted-foreground font-normal">You are sending</CardTitle>
            <div className="text-4xl font-mono text-primary font-bold mt-2">
              {formatAmount(amountVal.toString(), 'VND')}
            </div>
          </CardHeader>
          <CardContent className="space-y-4 pt-4 text-sm">
            <div className="flex justify-between border-b pb-2">
              <span className="text-muted-foreground">From</span>
              <span className="font-medium text-right">
                {fromAcc?.accountNumber}
                <div className="text-xs text-muted-foreground font-normal">
                  Bal: {formatAmount(fromAcc?.balance.toString() || '0')}
                </div>
              </span>
            </div>
            <div className="flex justify-between border-b pb-2">
              <span className="text-muted-foreground">To</span>
              <span className="font-medium">{data.toAccountId}</span>
            </div>
            <div className="flex justify-between border-b pb-2">
              <span className="text-muted-foreground">Ref</span>
              <span className="font-medium text-right break-words max-w-[200px]">{data.reference || '—'}</span>
            </div>
            <div className="flex justify-between border-b pb-2">
              <span className="text-muted-foreground">Fee</span>
              <span className="font-medium text-success-600">Free ✓</span>
            </div>
            <div className="flex justify-between pt-2">
              <span className="text-muted-foreground">After</span>
              <span className="font-medium font-mono">{formatAmount(balanceAfter.toString(), 'VND')}</span>
            </div>
          </CardContent>
        </Card>

        <div className="space-y-3">
          <Button 
            type="button" 
            size="lg" 
            className="w-full" 
            variant="destructive"
            onClick={onConfirm}
            disabled={transferMutation.isPending}
          >
            {transferMutation.isPending ? 'Processing...' : 'Confirm & Send'}
          </Button>
          <p className="text-xs text-center text-muted-foreground">This action cannot be undone</p>
          <Button 
            type="button" 
            variant="ghost" 
            className="w-full"
            onClick={() => setStep('input')}
            disabled={transferMutation.isPending}
          >
            <ArrowLeft className="mr-2 h-4 w-4" /> Edit
          </Button>
        </div>
      </motion.div>
    );
  };

  const renderResultStep = () => {
    if (!resultState) return null;

    if (resultState.status === 'success') {
      const tx = resultState.data;
      return (
        <motion.div
          initial={{ opacity: 0, scale: 0.95 }}
          animate={{ opacity: 1, scale: 1 }}
          className="space-y-8 text-center pt-8"
        >
          <motion.div 
            initial={{ scale: 0 }}
            animate={{ scale: 1 }}
            transition={{ type: 'spring', stiffness: 200, damping: 15 }}
            className="flex justify-center"
          >
            <CheckCircle className="h-20 w-20 text-success-600" />
          </motion.div>
          
          <div>
            <h2 className="text-2xl font-display font-semibold">Money Sent!</h2>
            <p className="text-sm text-muted-foreground mt-2">
              {formatAmount(tx.amount.toString(), 'VND')} sent<br/>to {form.getValues().toAccountId}
            </p>
          </div>

          <Card className="text-left">
            <CardContent className="space-y-3 pt-6 text-sm">
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Transaction ID</span>
                <span className="font-mono text-xs cursor-pointer active:opacity-50" onClick={() => {
                  navigator.clipboard.writeText(tx.transferId);
                  toast.success('Copied to clipboard');
                }}>
                  {tx.transferId.substring(0, 12)}... 📋
                </span>
              </div>
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Date</span>
                <span className="font-medium">{formatDate(tx.createdAt || new Date().toISOString())}</span>
              </div>
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Amount</span>
                <span className="font-medium text-danger-500">-{formatAmount(tx.amount.toString(), 'VND')}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-muted-foreground">Status</span>
                <span className="font-medium text-success-600">Completed ✓</span>
              </div>
            </CardContent>
          </Card>

          <div className="space-y-3 pt-4">
            <Button 
              type="button" 
              variant="outline" 
              className="w-full"
              onClick={() => {
                form.reset({ ...form.getValues(), amount: '', reference: '' });
                setStep('input');
                setResultState(null);
              }}
            >
              Send Again
            </Button>
            <Button 
              type="button" 
              className="w-full"
              onClick={() => router.push('/dashboard')}
            >
              Back to Home
            </Button>
          </div>
        </motion.div>
      );
    }

    // Error State
    const parsedError = parseApiError(resultState.error);
    return (
      <motion.div
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        className="space-y-8 text-center pt-8"
      >
        <motion.div 
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          className="flex justify-center"
        >
          <AlertCircle className="h-20 w-20 text-danger-500" />
        </motion.div>
        
        <h2 className="text-2xl font-bold">Transfer Failed</h2>

        <Alert variant="destructive" className="text-left">
          <AlertTitle>Operation could not be completed</AlertTitle>
          <AlertDescription>
            {getUserMessage(parsedError.code)}
            {parsedError.details && parsedError.details.length > 0 && (
              <ul className="list-disc pl-4 mt-2">
                {parsedError.details.map((d, i) => <li key={i}>{d.message}</li>)}
              </ul>
            )}
          </AlertDescription>
        </Alert>

        <div className="space-y-3 pt-4">
          <Button 
            type="button" 
            variant="outline" 
            className="w-full"
            onClick={() => setStep('input')}
          >
            Try Again
          </Button>
          <Button 
            type="button" 
            variant="ghost" 
            className="w-full"
            onClick={() => router.push('/dashboard')}
          >
            Back to Home
          </Button>
        </div>
      </motion.div>
    );
  };

  return (
    <div className="max-w-md mx-auto w-full">
      <Form {...form}>
        <form onSubmit={(e) => e.preventDefault()}>
          <AnimatePresence mode="wait">
            {step === 'input' && <div key="input">{renderInputStep()}</div>}
            {step === 'review' && <div key="review">{renderReviewStep()}</div>}
            {step === 'result' && <div key="result">{renderResultStep()}</div>}
          </AnimatePresence>
        </form>
      </Form>
    </div>
  );
}
