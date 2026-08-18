import { expect, Page } from '@playwright/test';

export async function loginAsReviewer(page: Page): Promise<void> {
  await page.goto('/login');
  await page.getByTestId('login-enter').click();
  await page.locator('#username').waitFor({ state: 'visible', timeout: 20_000 });
  await page.locator('#username').fill('revisor');
  await page.locator('#password').fill('OncoIA!demo2026');
  await page.locator('#kc-login').click();
  await expect(page).toHaveURL(/dashboard/, { timeout: 30_000 });
}
