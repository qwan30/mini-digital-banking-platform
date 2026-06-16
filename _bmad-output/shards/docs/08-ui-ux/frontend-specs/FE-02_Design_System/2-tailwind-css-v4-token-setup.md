# 2. Tailwind CSS v4 Token Setup

Tailwind v4 replaces `tailwind.config.js` with **CSS-first configuration** via `@theme` in your global CSS file.

## 2.1 `app/globals.css` — Revolut Color System

```css
@import "tailwindcss";

@theme {
  /* Revolut Primary */
  --color-rui-dark:          #191c1f;   /* Primary dark, button bg, text */
  --color-rui-white:         #ffffff;   /* Pure white, light surfaces */
  --color-rui-light-surface: #f4f4f4;   /* Secondary button bg */

  /* Revolut Brand / Interactive */
  --color-rui-blue:         #494fdf;    /* Primary brand blue */
  --color-rui-action-blue:  #4f55f1;    /* Header accent */
  --color-rui-blue-text:    #376cd5;    /* Link blue */

  /* Semantic Colors */
  --color-rui-danger:       #e23b4a;    /* Error / destructive */
  --color-rui-deep-pink:    #e61e49;    /* Critical accent */
  --color-rui-warning:      #ec7e00;    /* Warning states */
  --color-rui-yellow:       #b09000;    /* Attention */
  --color-rui-teal:         #00a87e;    /* Success / positive */
  --color-rui-light-green:  #428619;    /* Secondary success */
  --color-rui-light-blue:   #007bc2;    /* Informational */
  --color-rui-brown:        #936d62;    /* Warm neutral accent */

  /* Neutral Scale */
  --color-rui-slate:        #505a63;    /* Secondary text */
  --color-rui-gray:         #8d969e;    /* Muted text */
  --color-rui-gray-tone:    #c9c9cd;    /* Borders / dividers */

  /* Font Families — Revolut aesthetic */
  --font-display: 'Aeonik Pro', 'Plus Jakarta Sans', system-ui, sans-serif;
  --font-body:    'Inter', 'DM Sans', system-ui, sans-serif;
  --font-mono:    'JetBrains Mono', 'Courier New', monospace;

  /* Border Radius */
  --radius-sm:   6px;
  --radius-md:   10px;
  --radius-lg:   14px;
  --radius-xl:   20px;
  --radius-pill: 9999px;  /* Universal button radius */
}

/* shadcn/ui CSS variable overrides — Revolut dark-first aesthetic */
:root {
  --background: 0 0% 100%;                 /* #ffffff */
  --foreground: 0 0% 10%;                  /* Near-black text #191c1f */
  --card: 0 0% 100%;
  --card-foreground: 0 0% 10%;
  --primary: 267 85% 59%;                  /* Revolut Blue #494fdf */
  --primary-foreground: 0 0% 100%;         /* White text on blue */
  --secondary: 0 0% 96%;                   /* Light surface #f4f4f4 */
  --secondary-foreground: 0 0% 10%;
  --muted: 0 0% 96%;
  --muted-foreground: 0 0% 55%;            /* Medium gray */
  --destructive: 358 82% 55%;              /* Danger red #e23b4a */
  --destructive-foreground: 0 0% 100%;
  --border: 0 0% 88%;                      /* Light border */
  --input: 0 0% 96%;
  --ring: 267 85% 59%;                     /* Revolut Blue focus ring */
  --radius: 0.625rem;
}

.dark {
  --background: 0 0% 10%;                  /* Deep dark #191c1f */
  --foreground: 0 0% 96%;                  /* Off-white text #f4f4f4 */
  --card: 0 0% 12%;
  --card-foreground: 0 0% 96%;
  --primary: 267 85% 65%;                  /* Lighter blue in dark */
  --primary-foreground: 0 0% 10%;
  --secondary: 0 0% 17%;
  --secondary-foreground: 0 0% 96%;
  --muted: 0 0% 20%;
  --muted-foreground: 0 0% 65%;
  --destructive: 358 82% 60%;
  --border: 0 0% 20%;
  --input: 0 0% 17%;
}

.amount {
  font-family: var(--font-mono);
  font-variant-numeric: tabular-nums;
  letter-spacing: -0.02em;
}

/* Revolut typography utility classes */
.display-mega {
  font-family: var(--font-display);
  font-size: 8.5rem;
  font-weight: 500;
  line-height: 1.00;
  letter-spacing: -2.72px;
}

.display-hero {
  font-family: var(--font-display);
  font-size: 5rem;
  font-weight: 500;
  line-height: 1.00;
  letter-spacing: -0.8px;
}

.heading-section {
  font-family: var(--font-display);
  font-size: 3rem;
  font-weight: 500;
  line-height: 1.21;
  letter-spacing: -0.48px;
}
```

## 2.2 Key v3 → v4 Changes

| Feature          | v3                          | v4                                  |
|------------------|-----------------------------|--------------------------------------|
| Config file      | `tailwind.config.js`        | CSS `@theme {}` in `globals.css`    |
| Custom colors    | `theme.extend.colors`       | `--color-*` in `@theme`             |
| Custom fonts     | `theme.extend.fontFamily`   | `--font-*` in `@theme`              |
| Container queries| Plugin required             | Built-in `@container`               |
| P3 colors        | Not supported               | `oklch()` supported                 |
| `@apply`         | ✅                          | ✅ unchanged                         |

---
