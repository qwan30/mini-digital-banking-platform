# Component Animation Use Cases

## Loading & Submission

**Button submit state**
- On click: button → `disabled`, text fade out (150ms)
- Spinner fade in (150ms), centered
- On success/error: alert entrance (300ms slide-up), form accessible again
- **Don't hide** result state behind animation — error/success visible immediately

```typescript
<motion.button
  disabled={isSubmitting}
  animate={{ opacity: isSubmitting ? 0.6 : 1 }}
  transition={{ duration: MOTION_DURATION.FAST }}
>
  {isSubmitting ? <Loader2 className="animate-spin" /> : 'Submit'}
</motion.button>
```

## Form Interactions

**Password strength bar**
- Width animates on input change (150ms ease-out)
- Colour transitions match width (same duration, no stagger)

```typescript
<motion.div
  animate={{ width: `${strengthPercent}%` }}
  transition={{ duration: MOTION_DURATION.FAST, ease: MOTION_EASE.EASE_OUT }}
  className="h-1.5 bg-success-500 rounded-full"
/>
```

**Form field error message**
- Slide up + fade in (150ms) on validation trigger
- Red text in `danger` colour
- **Don't hide** the error behind animation — appear immediately

```typescript
<AnimatePresence mode="wait">
  {error && (
    <motion.div
      key="error"
      initial={{ opacity: 0, y: -10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -10 }}
      transition={{ duration: MOTION_DURATION.FAST }}
      className="text-sm text-danger-500"
    >
      {error.message}
    </motion.div>
  )}
</AnimatePresence>
```

## Account & Balance Display

**Balance count-up on dashboard load**
- Old balance → new balance, count animate over 500ms
- Uses `MotionConfig` for synchronised timing
- **Don't block** access to account actions during count-up

```typescript
<motion.div className="text-display-md font-bold">
  <motion.span
    key={accountId} // Remount on account change
    initial={{ opacity: 0 }}
    animate={{ opacity: 1 }}
  >
    <MotionValue
      from={previousBalance}
      to={currentBalance}
      duration={MOTION_DURATION.SLOW}
    />
  </motion.span>
</motion.div>
```

## Card & Container Entrance

**Account card list (staggered)**
- First card enters immediately (150ms slide-up)
- Subsequent cards stagger by 100ms each (max 5 cards visible)
- **Don't stagger** beyond the viewport; only visible cards animate

```typescript
<motion.div
  initial="hidden"
  animate="visible"
  variants={{
    visible: {
      transition: {
        staggerChildren: 0.1,
        delayChildren: 0,
      },
    },
  }}
>
  {accounts.map((account, idx) => (
    <motion.div
      key={account.id}
      variants={MOTION_VARIANT.slideUp}
      transition={{ ...MOTION_VARIANT.slideUp.transition, delay: idx * 0.05 }}
    >
      <AccountCard account={account} />
    </motion.div>
  ))}
</motion.div>
```

## Modal & Alert Entrance

**Alert success/error**
- Slide up from bottom + fade in (300ms ease-out)
- Auto-dismiss after 4s (success only)
- **Keep dismissible** throughout animation

```typescript
<AnimatePresence>
  {showAlert && (
    <motion.div
      initial={MOTION_VARIANT.slideUp.initial}
      animate={MOTION_VARIANT.slideUp.animate}
      exit={MOTION_VARIANT.slideUp.exit}
      transition={MOTION_VARIANT.slideUp.transition}
      className="fixed bottom-4 right-4"
    >
      <Alert variant={alertType}>{message}</Alert>
    </motion.div>
  )}
</AnimatePresence>
```

**Modal/dialog entrance**
- Backdrop fade in (300ms)
- Content scale in (300ms ease-out) from centre
- Synchronised via `AnimatePresence`

```typescript
<AnimatePresence>
  {isOpen && (
    <>
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
        transition={{ duration: MOTION_DURATION.NORMAL }}
        className="fixed inset-0 bg-black/50"
      />
      <motion.div
        initial={MOTION_VARIANT.scaleIn.initial}
        animate={MOTION_VARIANT.scaleIn.animate}
        exit={MOTION_VARIANT.scaleIn.exit}
        transition={MOTION_VARIANT.scaleIn.transition}
      >
        <Dialog>{children}</Dialog>
      </motion.div>
    </>
  )}
</AnimatePresence>
```
