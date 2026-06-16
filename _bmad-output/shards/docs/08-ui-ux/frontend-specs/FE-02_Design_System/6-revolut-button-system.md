# 6. Revolut Button System

All buttons use **pill shape (9999px radius)** with **generous padding**. No button shape variations — consistency is key.

## 6.1 Button Variants

**Primary Dark Pill**
```css
background: #191c1f;
color: #ffffff;
padding: 14px 32px;
border-radius: 9999px;
font-weight: 500;
line-height: 1.4;
```

**Secondary Light Pill**
```css
background: #f4f4f4;
color: #000000;
padding: 14px 34px;
border-radius: 9999px;
font-weight: 500;
```

**Outlined Pill**
```css
background: transparent;
color: #191c1f;
border: 2px solid #191c1f;
padding: 14px 32px;
border-radius: 9999px;
font-weight: 500;
```

**Ghost on Dark**
```css
background: rgba(244, 244, 244, 0.1);
color: #f4f4f4;
border: 2px solid #f4f4f4;
padding: 14px 32px;
border-radius: 9999px;
```

## 6.2 Button shadcn/ui Implementation

```typescript
// components/ui/button.tsx — extend with Revolut variants
import * as React from "react"
import { Slot } from "@radix-ui/react-slot"
import { cva, type VariantProps } from "class-variance-authority"
import { cn } from "@/lib/utils"

const buttonVariants = cva(
  "inline-flex items-center justify-center whitespace-nowrap text-base font-medium ring-offset-background transition-opacity focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50",
  {
    variants: {
      variant: {
        default:   "bg-[#191c1f] text-white hover:opacity-85 rounded-full",
        secondary: "bg-[#f4f4f4] text-black hover:opacity-85 rounded-full",
        outline:   "border-2 border-[#191c1f] bg-transparent text-[#191c1f] hover:bg-[#191c1f] hover:text-white rounded-full",
        ghost:     "bg-white/10 text-white border-2 border-white hover:bg-white/20 rounded-full",
        destructive: "bg-[#e23b4a] text-white hover:opacity-85 rounded-full",
      },
      size: {
        default: "px-8 py-3",      /* 14px 32px */
        sm:      "px-6 py-2 text-sm",
        lg:      "px-10 py-4",
        icon:    "h-10 w-10",
      },
    },
    defaultVariants: {
      variant: "default",
      size: "default",
    },
  }
)

export interface ButtonProps
  extends React.ButtonHTMLAttributes<HTMLButtonElement>,
    VariantProps<typeof buttonVariants> {
  asChild?: boolean
}

const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
  ({ className, variant, size, asChild = false, ...props }, ref) => {
    const Comp = asChild ? Slot : "button"
    return (
      <Comp className={cn(buttonVariants({ variant, size, className }))} ref={ref} {...props} />
    )
  }
)
Button.displayName = "Button"

export { Button, buttonVariants }
```

---
