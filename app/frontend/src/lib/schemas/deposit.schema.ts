import { z } from 'zod';

export const depositSchema = z.object({
  amount: z.string().refine(v => {
    const n = parseFloat(v.replace(/,/g, ''));
    return !isNaN(n) && n > 0;
  }, 'Enter a valid amount greater than 0'),
});

export type DepositFormData = z.infer<typeof depositSchema>;
