import { defineConfig, devices } from '@playwright/test';

const port = process.env.REAL_PLAYWRIGHT_PORT ?? '3101';
const frontendBaseURL = process.env.REAL_FRONTEND_BASE_URL ?? `http://127.0.0.1:${port}`;
const backendBaseURL =
  process.env.NEXT_PUBLIC_API_BASE_URL ??
  process.env.REAL_API_BASE_URL ??
  'http://127.0.0.1:8080/api/v1';

export default defineConfig({
  testDir: './e2e',
  testMatch: /real-stack-e2e\.spec\.ts/,
  fullyParallel: false,
  forbidOnly: true,
  retries: 0,
  workers: 1,
  reporter: 'html',
  use: {
    baseURL: frontendBaseURL,
    trace: 'on-first-retry',
  },
  projects: [
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'] },
    },
  ],
  webServer: process.env.REAL_FRONTEND_BASE_URL
    ? undefined
    : {
        command: `npm run dev -- --hostname 127.0.0.1 --port ${port}`,
        url: frontendBaseURL,
        reuseExistingServer: false,
        env: {
          NEXT_PUBLIC_API_BASE_URL: backendBaseURL,
        },
      },
});
