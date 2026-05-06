import { test, expect } from '@playwright/test';

test.describe('Money Movement Flows', () => {
  test.beforeEach(async ({ page }) => {
    // Mock user profile
    await page.route('**/api/users/me', async route => {
      await route.fulfill({ json: { id: 'user-1', name: 'Test User' } });
    });

    // Mock accounts list
    await page.route('**/api/accounts', async route => {
      await route.fulfill({
        json: [
          { id: 'acc-1', accountNumber: '123456789', balance: 50000, currency: 'VND', type: 'CHECKING' },
          { id: 'acc-2', accountNumber: '987654321', balance: 10000, currency: 'VND', type: 'SAVINGS' }
        ]
      });
    });
    
    // Mock single account details
    await page.route('**/api/accounts/acc-1', async route => {
      await route.fulfill({
        json: { id: 'acc-1', accountNumber: '123456789', balance: 50000, currency: 'VND', type: 'CHECKING' }
      });
    });
  });

  test('Deposit Flow', async ({ page }) => {
    // Mock deposit endpoint
    await page.route('**/api/accounts/acc-1/deposit', async route => {
      await route.fulfill({ status: 200, json: { message: 'Success' } });
    });

    await page.goto('/deposit/acc-1');
    
    // Wait for account info to load
    await expect(page.getByText('Deposit to 123456789')).toBeVisible();

    // Use quick amount button
    await page.getByRole('button', { name: '500K' }).click();
    await expect(page.getByLabel('Amount (VND)')).toHaveValue('500,000');

    // Submit
    await page.getByRole('button', { name: 'Deposit' }).click();

    // Wait for toast or success
    await expect(page.getByText('Deposit successful')).toBeVisible();
  });

  test('Transfer Flow', async ({ page }) => {
    // Mock transfer endpoint
    await page.route('**/api/transactions/transfer', async route => {
      await route.fulfill({ status: 200, json: { message: 'Success' } });
    });

    await page.goto('/transfer');

    // Wait for accounts to load
    await expect(page.getByText('Select account...')).toBeVisible();

    // Step 1: Input details
    await page.getByText('Select account...').click();
    await page.getByText('Checking • 123456789').click();
    
    await page.getByPlaceholder('e.g., 0123456789').fill('987654321');
    await page.getByLabel('Amount (VND)').fill('20000');
    
    await page.getByRole('button', { name: 'Continue' }).click();

    // Step 2: Review
    await expect(page.getByText('Review Transfer')).toBeVisible();
    await expect(page.getByText('20,000 VND')).toBeVisible();
    
    await page.getByRole('button', { name: 'Confirm Transfer' }).click();

    // Step 3: Success
    await expect(page.getByText('Transfer Successful')).toBeVisible();
  });
});
