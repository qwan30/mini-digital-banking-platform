'use client';

import { useForm, useWatch } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { ArrowLeft } from 'lucide-react';
import { useRouter } from 'next/navigation';
import { use } from 'react';

import { withdrawSchema, WithdrawFormData } from '@/lib/schemas/withdraw.schema';
import { useAccount, useWithdraw } from '@/hooks/useAccounts';
import { formatAmount } from '@/lib/format';
import { parseApiError } from '@/lib/error-messages';

import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from '@/components/ui/form';

export default function WithdrawPage({ params }: { params: Promise<{ accountId: string }> }) {
  const resolvedParams = use(params);
  const router = useRouter();
  const accountId = resolvedParams.accountId;
  
  const { data: account, isLoading } = useAccount(accountId);
  const withdrawMutation = useWithdraw(accountId);

  const form = useForm<WithdrawFormData>({
    resolver: zodResolver(withdrawSchema(String(account?.balance || 0))),
    defaultValues: { amount: '' },
    mode: 'onChange',
  });

  const amountStr = useWatch({ control: form.control, name: 'amount' });
  const numericAmount = parseFloat(amountStr?.replace(/,/g, '') || '0');
  const accountBalance = account?.balance || 0;
  const remaining = accountBalance - numericAmount;
  const exceedsBalance = numericAmount > accountBalance;

  const onSubmit = (data: WithdrawFormData) => {
    const amountVal = data.amount.replace(/,/g, '');
    withdrawMutation.mutate(amountVal, {
      onSuccess: () => {
        router.push(`/accounts/${accountId}`);
      },
      onError: (error) => {
        const parsed = parseApiError(error);
        if (parsed.code === 'VALIDATION_ERROR' && parsed.details?.length) {
          parsed.details.forEach(detail => {
            form.setError(detail.field as keyof WithdrawFormData, { message: detail.message });
          });
        }
      }
    });
  };

  const handleWithdrawAll = () => {
    if (account) {
      const formatted = new Intl.NumberFormat('en-US').format(account.balance);
      form.setValue('amount', formatted, { shouldValidate: true, shouldDirty: true });
    }
  };

  if (isLoading) return <div className="p-8 text-center text-muted-foreground">Loading...</div>;
  if (!account) return <div className="p-8 text-center text-muted-foreground">Account not found</div>;

  return (
    <div className="container max-w-md py-8">
      <div className="flex items-center mb-8">
        <Button variant="ghost" size="icon" onClick={() => router.back()} className="mr-2">
          <ArrowLeft className="h-5 w-5" />
        </Button>
        <h1 className="text-xl font-bold">Withdraw from {account.accountNumber}</h1>
      </div>

      <div className="mb-8 p-6 bg-muted/50 rounded-xl">
        <p className="text-sm text-muted-foreground mb-1">Available</p>
        <div className="text-3xl font-mono font-bold text-primary">
          {formatAmount(account.balance.toString(), account.currency)}
        </div>
      </div>

      <Form {...form}>
        <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-6">
          <FormField
            control={form.control}
            name="amount"
            render={({ field }) => (
              <FormItem>
                <FormLabel>Amount ({account.currency})</FormLabel>
                <FormControl>
                  <Input 
                    {...field} 
                    className="font-mono text-right text-lg" 
                    inputMode="numeric"
                    onChange={(e) => {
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
                
                <div className="flex flex-col gap-1 mt-2">
                  <div className={`text-sm ${exceedsBalance ? 'text-danger-500 font-medium' : 'text-success-600'}`}>
                    {exceedsBalance 
                      ? '⚠ Exceeds available balance' 
                      : `Remaining after: ${formatAmount(remaining.toString(), account.currency)}`}
                  </div>
                </div>

                <div className="pt-2">
                  <Button 
                    type="button" 
                    variant="ghost" 
                    size="sm" 
                    className="text-primary"
                    onClick={handleWithdrawAll}
                  >
                    Withdraw all
                  </Button>
                </div>
                
                <FormMessage />
              </FormItem>
            )}
          />

          <Button 
            type="submit" 
            size="lg" 
            className="w-full"
            disabled={!form.formState.isValid || exceedsBalance || withdrawMutation.isPending}
          >
            {withdrawMutation.isPending ? 'Processing...' : 'Withdraw'}
          </Button>
        </form>
      </Form>
    </div>
  );
}
