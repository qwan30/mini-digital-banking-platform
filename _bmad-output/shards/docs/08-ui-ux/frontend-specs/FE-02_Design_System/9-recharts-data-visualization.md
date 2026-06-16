# 9. Recharts Data Visualization

## 9.1 Balance Trend (Dashboard — P1)

```typescript
import {
  AreaChart, Area, XAxis, YAxis,
  CartesianGrid, Tooltip, ResponsiveContainer
} from 'recharts'

export function BalanceChart({ data }: { data: BalanceDataPoint[] }) {
  return (
    <ResponsiveContainer width="100%" height={180}>
      <AreaChart data={data}>
        <defs>
          <linearGradient id="grad" x1="0" y1="0" x2="0" y2="1">
            <stop offset="5%"  stopColor="hsl(var(--primary))" stopOpacity={0.15} />
            <stop offset="95%" stopColor="hsl(var(--primary))" stopOpacity={0} />
          </linearGradient>
        </defs>
        <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
        <XAxis dataKey="date"
          tick={{ fontSize: 11, fill: 'hsl(var(--muted-foreground))' }}
          tickLine={false} axisLine={false} />
        <YAxis
          tick={{ fontSize: 11, fill: 'hsl(var(--muted-foreground))' }}
          tickLine={false} axisLine={false}
          tickFormatter={v => `${(v/1000000).toFixed(1)}M`} />
        <Tooltip
          contentStyle={{
            background: 'hsl(var(--card))',
            border: '1px solid hsl(var(--border))',
            borderRadius: '8px', fontSize: 12,
          }}
          formatter={(v: number) => [formatAmount(v.toString()), 'Balance']}
        />
        <Area type="monotone" dataKey="balance"
          stroke="hsl(var(--primary))" strokeWidth={2}
          fill="url(#grad)" dot={false}
          activeDot={{ r: 4, fill: 'hsl(var(--primary))' }}
        />
      </AreaChart>
    </ResponsiveContainer>
  )
}
```

> **Note:** All Recharts colors use `hsl(var(--...))` CSS variables → auto-adapt to dark mode.

---
