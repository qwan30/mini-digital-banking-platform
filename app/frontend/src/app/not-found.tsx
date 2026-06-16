'use client';

import Link from 'next/link';
import { motion } from 'motion/react';
import { Home } from 'lucide-react';
import { Button } from '@/components/ui/button';

export default function NotFound() {
  return (
    <div className="min-h-screen flex items-center justify-center p-4 bg-background">
      <div className="max-w-md w-full text-center space-y-8">
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5 }}
          className="space-y-4"
        >
          <div className="text-8xl font-mono font-bold text-primary tracking-tighter">
            404
          </div>
          <h1 className="text-2xl font-bold tracking-tight">
            Page not found
          </h1>
          <p className="text-muted-foreground max-w-sm mx-auto">
            The page you are looking for does not exist or has been moved. Let us get you back on track.
          </p>
        </motion.div>

        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 0.3, duration: 0.5 }}
        >
          <Link href="/dashboard">
            <Button size="lg" className="w-full sm:w-auto">
              <Home className="mr-2 h-4 w-4" />
              Go Home
            </Button>
          </Link>
        </motion.div>
      </div>
    </div>
  );
}
