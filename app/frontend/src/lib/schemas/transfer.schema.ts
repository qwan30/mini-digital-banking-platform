import { z } from 'zod';

export const transferSchema = z.object({
  fromAccountId: z.string().uuid('Select an account'),
  toAccountId:   z.string().min(1, 'Recipient account is required'),
  amount:        z.string()
    .min(1,       'Amount is required')
    .refine(v => {
      const n = parseFloat(v.replace(/,/g, ''));
      return !isNaN(n) && n > 0;
    }, 'Amount must be greater than 0'),
  reference:     z.string().max(255).optional(),
}).refine(d => d.fromAccountId !== d.toAccountId, {
  message: "Can't transfer to the same account",
  path:    ['toAccountId'],
});

export type TransferFormData = z.infer<typeof transferSchema>;
