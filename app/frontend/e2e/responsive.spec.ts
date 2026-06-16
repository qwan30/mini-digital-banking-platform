import { test, expect, Page } from '@playwright/test';

const appPort = process.env.PLAYWRIGHT_PORT ?? '3100';
const appUrl = process.env.PLAYWRIGHT_BASE_URL ?? `http://127.0.0.1:${appPort}`;

const accountsEnvelope = {
  data: [
    {
      accountId: '11111111-1111-4111-8111-111111111111',
      userId: '11111111-1111-4111-8111-111111111101',
      accountNumber: '123456789',
      accountType: 'CHECKING',
      balance: 50000,
      currency: 'VND',
      status: 'ACTIVE',
      createdAt: '2026-05-23T00:00:00Z',
    },
  ],
  meta: { requestId: 'responsive-e2e', timestamp: '2026-05-23T00:00:00Z' },
};

async function mockAuthenticatedDashboard(page: Page) {
  await page.context().addCookies([
    {
      name: 'auth-token',
      value: 'test-token',
      url: appUrl,
    },
  ]);
  await page.route('**/accounts', async route => {
    await route.fulfill({ json: accountsEnvelope });
  });
}

test.describe('Responsive shell', () => {
  test('desktop viewport renders the primary sidebar navigation', async ({ page }) => {
    await mockAuthenticatedDashboard(page);
    await page.setViewportSize({ width: 1280, height: 900 });

    await page.goto('/dashboard');

    await expect(page.getByRole('navigation', { name: 'Primary' })).toBeVisible();
    await expect(page.getByRole('button', { name: 'Open navigation menu' })).toBeHidden();
    await expect(page.locator('main').getByRole('link', { name: 'Transfer' })).toHaveAttribute('href', '/transfer');
  });

  test('mobile viewport renders single-column dashboard content with menu access', async ({ page }) => {
    await mockAuthenticatedDashboard(page);
    await page.setViewportSize({ width: 390, height: 844 });

    await page.goto('/dashboard');

    await expect(page.getByRole('button', { name: 'Open navigation menu' })).toBeVisible();
    await expect(page.getByRole('navigation', { name: 'Primary' })).toBeHidden();
    await expect(page.getByText(/Good morning/)).toBeVisible();
  });

  test('tablet viewport opens navigation from the hamburger button', async ({ page }) => {
    await mockAuthenticatedDashboard(page);
    await page.setViewportSize({ width: 768, height: 1024 });

    await page.goto('/dashboard');
    await page.getByRole('button', { name: 'Open navigation menu' }).click();

    await expect(page.getByRole('navigation', { name: 'Mobile primary' })).toBeVisible();
    await expect(page.getByRole('link', { name: 'Dashboard' })).toBeVisible();
  });
});
