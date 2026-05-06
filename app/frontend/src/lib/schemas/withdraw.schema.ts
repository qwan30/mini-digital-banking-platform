import { z } from 'zod';
import { formatAmount } from '@/lib/format';

export const withdrawSchema = (availableBalance: string) => z.object({
  amount: z.string().refine(v => {
    const n = parseFloat(v.replace(/,/g, ''));
    const avail = parseFloat(availableBalance);
    return !isNaN(n) && n > 0 && n <= avail;
  }, `Cannot exceed available balance of ${formatAmount(availableBalance)}`),
});

export type WithdrawFormData = z.infer<ReturnType<typeof withdrawSchema>>;
