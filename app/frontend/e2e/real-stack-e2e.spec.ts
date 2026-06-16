import { expect, test } from '@playwright/test';

const runRealStack = process.env.RUN_REAL_STACK_E2E === '1';

test.describe('Real stack banking flow', () => {
  test.skip(!runRealStack, 'Set RUN_REAL_STACK_E2E=1 when backend and database are running.');

  test('registers, logs in, creates accounts, moves money, and views history', async ({ page }) => {
    const unique = Date.now();
    const email = `real-stack-${unique}@minibank.test`;
    const password = 'Password123';

    await page.goto('/register');
    await page.getByLabel('Full Name').fill('Real Stack User');
    await page.getByLabel('Email').fill(email);
    await page.getByLabel('Password', { exact: true }).fill(password);
    await page.getByLabel('Confirm Password').fill(password);
    await page.getByRole('button', { name: 'Create Account' }).click();

    await expect(page).toHaveURL(/\/login/);

    await page.getByLabel('Email').fill(email);
    await page.getByLabel('Password', { exact: true }).fill(password);
    await page.getByRole('button', { name: 'Sign In' }).click();
    await expect(page).toHaveURL(/\/dashboard/);

    await page.getByRole('link', { name: 'Accounts' }).click();
    await expect(page.getByRole('heading', { name: 'Your Accounts' })).toBeVisible();

    await page.getByRole('link', { name: 'New Account' }).click();
    await page.getByRole('button', { name: 'Create Account' }).click();
    await expect(page.getByText('Account created successfully')).toBeVisible();
    await expect(page).toHaveURL(/\/accounts$/);

    await page.getByRole('link', { name: 'New Account' }).click();
    await page.getByRole('button', { name: 'Create Account' }).click();
    await expect(page.getByText('Account created successfully')).toBeVisible();
    await expect(page).toHaveURL(/\/accounts$/);

    const accountLinks = page.locator('a[href^="/accounts/"]');
    await expect
      .poll(async () =>
        accountLinks.evaluateAll((links) =>
          links.filter((link) => /^\/accounts\/[0-9a-f-]{36}$/i.test(link.getAttribute('href') ?? '')).length
        )
      )
      .toBe(2);
    const accounts = await accountLinks.evaluateAll((links) =>
      links
        .map((link) => ({
          href: link.getAttribute('href') ?? '',
          number: link.textContent?.trim() ?? '',
        }))
        .filter((item) => /^\/accounts\/[0-9a-f-]{36}$/i.test(item.href))
    );
    expect(accounts).toHaveLength(2);

    const sourceAccountId = accounts[0].href.split('/').pop()!;
    const sourceAccountNumber = accounts[0].number;
    const targetAccountId = accounts[1].href.split('/').pop()!;

    await page.locator(`a[href="/deposit/${sourceAccountId}"]`).click();
    await expect(page.getByText(`Deposit to ${sourceAccountNumber}`)).toBeVisible();
    await page.getByLabel('Amount (VND)').fill('100000');
    await page.getByRole('button', { name: 'Deposit' }).click();
    await expect(page.getByText('Deposit successful')).toBeVisible();

    await page.goBack();
    await page.locator(`a[href="/withdraw/${sourceAccountId}"]`).click();
    await expect(page.getByText(`Withdraw from ${sourceAccountNumber}`)).toBeVisible();
    await page.getByLabel('Amount (VND)').fill('10000');
    await page.getByRole('button', { name: 'Withdraw', exact: true }).click();
    await expect(page).toHaveURL(new RegExp(`/accounts/${sourceAccountId}$`));

    await page.locator(`a[href="/transfer?from=${sourceAccountId}"]`).click();
    await expect(page.getByText('Send money')).toBeVisible();
    await page.getByText('Select account').click();
    await page.getByText(new RegExp(sourceAccountNumber)).click();
    await page.getByLabel('To account number').fill(targetAccountId);
    await page.getByLabel('Amount (VND)').fill('5000');
    await page.getByRole('button', { name: 'Review' }).click();
    await expect(page.getByText('Review transfer')).toBeVisible();
    await page.getByRole('button', { name: 'Confirm & Send' }).click();
    await expect(page.getByText('Money Sent!')).toBeVisible();

    await page.getByRole('button', { name: 'Back to Home' }).click();
    await page.getByRole('link', { name: 'Accounts' }).click();
    await page.locator(`a[href="/accounts/${sourceAccountId}"]`).click();

    await expect(page.getByRole('heading', { name: 'Transactions' })).toBeVisible();
    const transactionRows = page.getByRole('row');
    await expect(transactionRows.filter({ hasText: 'Deposit' })).toHaveCount(1);
    await expect(transactionRows.filter({ hasText: 'Withdraw' })).toHaveCount(1);
    await expect(transactionRows.filter({ hasText: 'Transfer Out' })).toHaveCount(1);
  });
});
