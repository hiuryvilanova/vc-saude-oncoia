import { test, expect } from '@playwright/test';
import { loginAsReviewer } from './helpers/auth';

test('reviewer asks RAG and receives extractive citation or refusal', async ({ page }) => {
  test.skip(process.env.E2E !== '1', 'E2E completo exige Compose no ar');
  test.setTimeout(90_000);

  await loginAsReviewer(page);

  await page.getByRole('link', { name: 'RAG' }).click();
  await page.getByTestId('rag-submit').click();
  await expect(page.getByTestId('rag-answer')).toBeVisible({ timeout: 20_000 });
  await expect(page.getByText(/ANSWERED|INSUFFICIENT_EVIDENCE/)).toBeVisible();
  await expect(page.getByText('Não calcula risco').first()).toBeVisible();
});
