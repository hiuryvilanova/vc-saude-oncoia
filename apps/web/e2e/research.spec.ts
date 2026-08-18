import { test, expect } from '@playwright/test';
import { loginAsReviewer } from './helpers/auth';

test('reviewer completes the synthetic research rehearsal', async ({ page }) => {
  test.skip(process.env.E2E !== '1', 'E2E completo exige Compose no ar');
  test.setTimeout(90_000);

  await loginAsReviewer(page);

  await page.getByRole('link', { name: 'Pesquisa', exact: true }).click();
  await expect(page.getByRole('heading', { name: /Laboratório de pesquisa/ })).toBeVisible();
  await expect(page.getByTestId('research-gate')).toBeVisible();
  await expect(page.getByText(/Dado real: bloqueado/)).toBeVisible();
  await expect(page.getByText(/Silencioso na assistência: bloqueado/)).toBeVisible();

  await page.getByTestId('build-cohort').first().click();
  await expect(page.getByTestId('freeze-cohort').first()).toBeVisible({ timeout: 20_000 });
  await page.getByTestId('freeze-cohort').first().click();
  await expect(page.getByTestId('inspect-cohort').first()).toBeVisible({ timeout: 20_000 });

  await page.getByTestId('inspect-cohort').first().click();
  await expect(page.getByTestId('research-quality')).toBeVisible({ timeout: 15_000 });
  await expect(page.getByTestId('research-temporal')).toBeVisible();
  await expect(page.getByTestId('research-external')).toBeVisible();
  await expect(page.getByText(/Não é validação temporal clínica/)).toBeVisible();

  await page.getByTestId('silent-eval').first().click();
  await expect(page.getByTestId('silent-run')).toBeVisible({ timeout: 30_000 });
  await expect(page.getByTestId('silent-run')).toContainText('Visível à assistência: false');
});
