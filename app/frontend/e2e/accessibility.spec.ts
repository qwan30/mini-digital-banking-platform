import { test, expect } from '@playwright/test';

test.describe('Accessibility basics', () => {
  test('login form exposes associated labels for keyboard and screen reader users', async ({ page }) => {
    await page.goto('/login');

    const email = page.getByLabel('Email');
    const password = page.getByLabel('Password', { exact: true });

    await expect(email).toBeVisible();
    await expect(email).toHaveAttribute('type', 'email');
    await expect(password).toBeVisible();
    await expect(password).toHaveAttribute('type', 'password');
  });

  test('login validation messages are associated with their inputs', async ({ page }) => {
    await page.goto('/login');

    const email = page.getByLabel('Email');
    await email.fill('not-an-email');
    await page.getByLabel('Password', { exact: true }).fill('secret');

    const error = page.getByText('Enter a valid email');
    await expect(error).toBeVisible();
    await expect(email).toHaveAttribute('aria-invalid', 'true');

    const describedBy = await email.getAttribute('aria-describedby');
    const errorId = await error.getAttribute('id');
    expect(describedBy).toContain(errorId);
  });

  test('login form follows visible keyboard focus order', async ({ page }) => {
    await page.goto('/login');

    await expect(page.getByLabel('Email')).toBeFocused();

    await page.keyboard.press('Tab');
    await expect(page.getByLabel('Password', { exact: true })).toBeFocused();

    await page.keyboard.press('Tab');
    await expect(page.getByRole('button', { name: 'Toggle password visibility' })).toBeFocused();
  });
});
