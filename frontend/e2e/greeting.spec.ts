import { expect, test } from '@playwright/test'

test('renders the greeting returned by the real backend', async ({ page }) => {
  const greetingResponse = page.waitForResponse(
    response => new URL(response.url()).pathname === '/api/greeting',
  )
  await page.goto('/')
  const response = await greetingResponse
  expect(response.status()).toBe(200)
  expect(response.headers()['content-type']).toContain('application/json')
  expect(await response.json()).toEqual({ message: 'Hello, World!' })
  await expect(page.getByRole('status')).toHaveText('Hello, World!')
  await expect(page.getByRole('alert')).toHaveCount(0)
})
