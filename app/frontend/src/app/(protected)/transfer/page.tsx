import { TransferForm } from '@/components/transfer-form';
import { Metadata } from 'next';

export const metadata: Metadata = {
  title: 'Transfer Money | MiniBank',
  description: 'Send money to another account securely.',
};

export default function TransferPage() {
  return (
    <div className="container max-w-2xl py-8">
      <TransferForm />
    </div>
  );
}
