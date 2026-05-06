'use client'

import React, { useEffect, useState } from 'react'
import { motion, useMotionValue, useTransform, animate } from 'framer-motion'
import { formatAmount } from '@/lib/format'

interface AnimatedBalanceProps {
  amount: number
  currency?: string
}

export function AnimatedBalance({ amount, currency = 'VND' }: AnimatedBalanceProps) {
  const [mounted, setMounted] = useState(false)
  const count = useMotionValue(0)
  const rounded = useTransform(count, (latest) => Math.round(latest))
  const display = useTransform(rounded, (latest) => formatAmount(latest.toString(), currency))

  useEffect(() => {
    setMounted(true)
    const controls = animate(count, amount, { duration: 1, ease: 'easeOut' })
    return controls.stop
  }, [amount, count])

  if (!mounted) {
    return <span>{formatAmount(amount.toString(), currency)}</span>
  }

  return <motion.span>{display}</motion.span>
}
