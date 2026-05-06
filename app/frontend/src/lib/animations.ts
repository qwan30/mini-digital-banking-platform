import type { Transition, Variants } from 'motion/react';

export const fadeUp = {
  initial: { opacity: 0, y: 12 },
  animate: { opacity: 1, y: 0 },
  exit: { opacity: 0, y: -8 },
  transition: { duration: 0.3, ease: [0.25, 0.1, 0.25, 1] } as Transition,
};

export const stagger = {
  container: {
    animate: {
      transition: { staggerChildren: 0.06 },
    },
  } as Variants,
  item: {
    initial: { opacity: 0, y: 16 },
    animate: { opacity: 1, y: 0 },
  } as Variants,
};

export const spring: Transition = {
  type: 'spring',
  stiffness: 300,
  damping: 30,
};

export const scaleIn = {
  initial: { opacity: 0, scale: 0.95 },
  animate: { opacity: 1, scale: 1 },
  exit: { opacity: 0, scale: 0.95 },
  transition: { duration: 0.2 } as Transition,
};
