"use client"

import { useEffect, useRef } from "react"
import { animate } from "motion/react"
import { formatCurrency } from "@/lib/currency"

interface AnimatedBalanceProps {
  value: number
  currency?: string
  className?: string
}

export function AnimatedBalance({ value, currency = "VND", className }: AnimatedBalanceProps) {
  const nodeRef = useRef<HTMLSpanElement>(null)

  useEffect(() => {
    const node = nodeRef.current
    if (!node) return

    const controls = animate(0, value, {
      duration: 1,
      ease: "easeOut",
      onUpdate(current) {
        node.textContent = formatCurrency(current, currency)
      },
    })

    return () => controls.stop()
  }, [value, currency])

  return <span ref={nodeRef} className={className}>{formatCurrency(0, currency)}</span>
}
