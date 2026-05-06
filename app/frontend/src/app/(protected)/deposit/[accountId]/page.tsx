'use client';

import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { ArrowLeft } from 'lucide-react';
import { useRouter } from 'next/navigation';
import { toast } from 'sonner';
import { use } from 'react';

import { depositSchema, DepositFormData } from '@/lib/schemas/deposit.schema';
import { formatAmount } from '@/lib/format';
import { AnimatedBalance } from '@/components/animated-balance';
import { parseApiError } from '@/lib/error-messages';
import { useAccount, useDeposit } from '@/hooks/useAccounts';

import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from '@/components/ui/form';

export default function DepositPage({ params }: { params: Promise<{ accountId: string }> }) {
  const resolvedParams = use(params);
  const router = useRouter();
  const accountId = resolvedParams.accountId;
  
  const { data: account, isLoading } = useAccount(accountId);
  const depositMutation = useDeposit(accountId);

  const form = useForm<DepositFormData>({
    resolver: zodResolver(depositSchema),
    defaultValues: { amount: '' },
    mode: 'onChange',
  });

  const onSubmit = (data: DepositFormData) => {
    const numericAmount = data.amount.replace(/,/g, '');
    depositMutation.mutate(numericAmount, {
      onSuccess: () => {
        form.reset({ amount: '' });
      },
      onError: (error) => {
        const parsed = parseApiError(error);
        if (parsed.code === 'VALIDATION_ERROR' && parsed.details?.length) {
          parsed.details.forEach(detail => {
            form.setError(detail.field as any, { message: detail.message });
          });
        }
      }
    });
  };

  const handleQuickAmount = (val: string) => {
    form.setValue('amount', val, { shouldValidate: true, shouldDirty: true });
  };

  if (isLoading) return <div className="p-8 text-center text-muted-foreground">Loading...</div>;
  if (!account) return <div className="p-8 text-center text-muted-foreground">Account not found</div>;

  return (
    <div className="container max-w-md py-8">
      <div className="flex items-center mb-8">
        <Button variant="ghost" size="icon" onClick={() => router.back()} className="mr-2">
          <ArrowLeft className="h-5 w-5" />
        </Button>
        <h1 className="text-xl font-bold">Deposit to {account.accountNumber}</h1>
      </div>

      <div className="text-center mb-8">
        <p className="text-sm text-muted-foreground mb-1">Current balance</p>
        <AnimatedBalance 
          value={account.balance} 
          currency={account.currency}
          className="text-3xl font-mono font-bold"
        />
      </div>

      <Form {...form}>
        <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-6">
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
                <div className="flex gap-2 mt-3 pt-2">
                  {['100,000', '500,000', '1,000,000', '5,000,000'].map(val => (
                    <Button 
                      key={val} 
                      type="button" 
                      variant="outline" 
                      size="sm" 
                      className="flex-1 rounded-full text-xs"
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

          <Button 
            type="submit" 
            size="lg" 
            className="w-full"
            disabled={!form.formState.isValid || depositMutation.isPending}
          >
            {depositMutation.isPending ? 'Processing...' : 'Deposit'}
          </Button>
        </form>
      </Form>
    </div>
  );
}
