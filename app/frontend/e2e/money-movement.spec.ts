import { test, expect } from '@playwright/test';

const appPort = process.env.PLAYWRIGHT_PORT ?? '3100';
const appUrl = process.env.PLAYWRIGHT_BASE_URL ?? `http://127.0.0.1:${appPort}`;

const primaryAccount = {
  accountId: '11111111-1111-4111-8111-111111111111',
  userId: '11111111-1111-4111-8111-111111111101',
  accountNumber: '123456789',
  accountType: 'CHECKING',
  balance: 50000,
  currency: 'VND',
  status: 'ACTIVE',
  createdAt: '2026-05-23T00:00:00Z',
};

const receiverAccount = {
  accountId: '22222222-2222-4222-8222-222222222222',
  userId: '22222222-2222-4222-8222-222222222102',
  accountNumber: '987654321',
  accountType: 'SAVINGS',
  balance: 10000,
  currency: 'VND',
  status: 'ACTIVE',
  createdAt: '2026-05-23T00:00:00Z',
};

const meta = { requestId: 'e2e-request', timestamp: '2026-05-23T00:00:00Z' };

test.describe('Money Movement Flows', () => {
  test.beforeEach(async ({ page }) => {
    await page.context().addCookies([
      {
        name: 'auth-token',
        value: 'test-token',
        url: appUrl,
      },
    ]);

    await page.route('**/users/me', async route => {
      await route.fulfill({
        json: {
          data: {
            userId: primaryAccount.userId,
            email: 'user@minibank.com',
            fullName: 'Test User',
            createdAt: '2026-05-23T00:00:00Z',
          },
          meta,
        },
      });
    });

    await page.route('**/accounts', async route => {
      await route.fulfill({
        json: { data: [primaryAccount, receiverAccount], meta },
      });
    });

    await page.route(`**/accounts/${primaryAccount.accountId}`, async route => {
      await route.fulfill({
        json: { data: primaryAccount, meta },
      });
    });
  });

  test('Deposit Flow', async ({ page }) => {
    await page.route(`**/accounts/${primaryAccount.accountId}/deposit`, async route => {
      await route.fulfill({
        status: 200,
        json: {
          data: {
            transactionId: '33333333-3333-4333-8333-333333333201',
            accountId: primaryAccount.accountId,
            type: 'DEPOSIT',
            amount: 500000,
            balanceBefore: 50000,
            balanceAfter: 550000,
            description: 'Deposit',
            createdAt: '2026-05-23T00:00:00Z',
          },
          meta,
        },
      });
    });

    await page.goto(`/deposit/${primaryAccount.accountId}`);

    await expect(page.getByText('Deposit to 123456789')).toBeVisible();

    await page.getByRole('button', { name: '500K' }).click();
    await expect(page.getByLabel('Amount (VND)')).toHaveValue('500,000');

    await page.getByRole('button', { name: 'Deposit' }).click();

    await expect(page.getByText('Deposit successful')).toBeVisible();
  });

  test('Transfer Flow', async ({ page }) => {
    await page.route('**/transactions/transfer', async route => {
      await route.fulfill({
        status: 201,
        json: {
          data: {
            transferId: '44444444-4444-4444-8444-444444444301',
            fromAccountId: primaryAccount.accountId,
            toAccountId: receiverAccount.accountId,
            amount: 20000,
            senderBalanceAfter: 30000,
            receiverBalanceAfter: 30000,
            createdAt: '2026-05-23T00:00:00Z',
          },
          meta,
        },
      });
    });

    await page.goto('/transfer');

    await expect(page.getByText('Select account')).toBeVisible();

    await page.getByText('Select account').click();
    await page.getByText(/123456789/).click();

    await page.getByLabel('To account number').fill(receiverAccount.accountId);
    await page.getByLabel('Amount (VND)').fill('20,000');

    await page.getByRole('button', { name: 'Review' }).click();

    await expect(page.getByText('Review transfer')).toBeVisible();
    await expect(page.getByText(/20\.000/)).toBeVisible();

    await page.getByRole('button', { name: 'Confirm & Send' }).click();

    await expect(page.getByText('Money Sent!')).toBeVisible();
  });

  test('Withdraw Flow blocks amounts above the available balance', async ({ page }) => {
    await page.goto(`/withdraw/${primaryAccount.accountId}`);

    await expect(page.getByText('Withdraw from 123456789')).toBeVisible();

    await page.getByLabel('Amount (VND)').fill('60,000');

    await expect(page.getByText(/Exceeds available balance/)).toBeVisible();
    await expect(page.getByRole('button', { name: 'Withdraw', exact: true })).toBeDisabled();
  });
});
