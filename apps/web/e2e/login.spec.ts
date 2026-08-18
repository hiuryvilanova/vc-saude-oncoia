import { test, expect } from '@playwright/test';
import { loginAsReviewer } from './helpers/auth';

test('login page states research positioning', async ({ page }) => {
  test.skip(process.env.E2E !== '1', 'E2E completo exige Compose no ar');
  await page.goto('/login');
  await expect(page.getByText('Não emite diagnóstico')).toBeVisible();
  await expect(page.getByText('Todos os pacientes, exames, avaliações e resultados apresentados são sintéticos.')).toBeVisible();
});

test('reviewer completes the synthetic vertical slice', async ({ page }) => {
  test.skip(process.env.E2E !== '1', 'E2E completo exige Compose no ar');
  test.setTimeout(90_000);

  await loginAsReviewer(page);

  await expect(page.getByText('Ambiente de pesquisa e apoio à decisão')).toBeVisible();
  await expect(page.getByText('Todos os pacientes, exames, avaliações e resultados apresentados são sintéticos.')).toBeVisible();
  await expect(page.getByRole('heading', { name: /Painel operacional/ })).toBeVisible();
  await expect(page.getByTestId('dashboard-participants')).toHaveText(/^\d+$/, { timeout: 15_000 });

  await page.getByRole('link', { name: 'Participantes' }).click();
  const displayName = `Participante E2E ${Date.now()}`;
  await page.getByLabel('Nome fictício').fill(displayName);
  await page.getByRole('button', { name: 'Cadastrar' }).click();
  await expect(page.getByText(displayName)).toBeVisible({ timeout: 15_000 });
  await page.locator('table a').first().click();
  await expect(page.getByRole('heading', { name: new RegExp(displayName) })).toBeVisible();

  await page.getByTestId('request-assessment').click();
  await expect(page.getByText('0.1.0-demo').first()).toBeVisible({ timeout: 20_000 });
  await expect(page.getByText('Score demonstrativo').first()).toBeVisible();

  await page.getByTestId('submit-review').first().click();
  await expect(page.getByText('REVIEWED').first()).toBeVisible({ timeout: 20_000 });

  await page.getByRole('link', { name: 'Fila de pesquisa' }).click();
  await expect(page.getByText('Esta fila não altera regulação assistencial real.')).toBeVisible();
  await expect(page.locator('tr.mat-mdc-row').first()).toBeVisible();

  await page.getByRole('link', { name: 'Auditoria' }).click();
  await expect(page.getByText('HUMAN_REVIEW_COMPLETED').first()).toBeVisible({ timeout: 15_000 });
});
