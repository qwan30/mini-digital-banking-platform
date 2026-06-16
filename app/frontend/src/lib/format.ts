export function formatAmount(amount: string | number, currency: string = 'VND'): string {
  const amountStr = String(amount)
  // Try to parse the string safely. If it fails, return the string.
  try {
    const num = parseFloat(amountStr)
    if (isNaN(num)) return amountStr

    // For VND, we usually don't need fraction digits
    const fractionDigits = currency === 'VND' ? 0 : 2
    
    return new Intl.NumberFormat('vi-VN', {
      style: 'currency',
      currency: currency,
      minimumFractionDigits: fractionDigits,
      maximumFractionDigits: fractionDigits,
    }).format(num)
  } catch {
    return amountStr
  }
}

export function formatDate(dateStr: string): string {
  try {
    const date = new Date(dateStr)
    return new Intl.DateTimeFormat('vi-VN', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    }).format(date)
  } catch {
    return dateStr
  }
}

export function addAmounts(aStr: string, bStr: string): string {
  // Very simplistic integer-cent arithmetic for two string amounts
  // Assumes at most 2 decimal places.
  const aCents = Math.round(parseFloat(aStr) * 100)
  const bCents = Math.round(parseFloat(bStr) * 100)
  return ((aCents + bCents) / 100).toFixed(2)
}

export function subtractAmounts(aStr: string, bStr: string): string {
  const aCents = Math.round(parseFloat(aStr) * 100)
  const bCents = Math.round(parseFloat(bStr) * 100)
  return ((aCents - bCents) / 100).toFixed(2)
}
