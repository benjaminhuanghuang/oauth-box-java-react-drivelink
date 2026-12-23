import { expect, test } from '@playwright/test'

test('unauthenticated visitor is redirected to login', async ({ page }) => {
  await page.route('**/api/auth/me', (route) => route.fulfill({ status: 401, body: '{}' }))

  await page.goto('/')

  await expect(page).toHaveURL(/\/login$/)
  await expect(page.getByText(/log in to drivelink/i)).toBeVisible()
})

test('logging in redirects to the connections page', async ({ page }) => {
  let loggedIn = false
  await page.route('**/api/auth/me', (route) =>
    route.fulfill({
      status: loggedIn ? 200 : 401,
      contentType: 'application/json',
      body: loggedIn ? JSON.stringify({ email: 'user@example.com' }) : '{}',
    }),
  )
  await page.route('**/api/auth/login', (route) => {
    loggedIn = true
    return route.fulfill({ status: 200, body: '{}' })
  })
  await page.route('**/api/connections', (route) =>
    route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({ status: 'NOT_CONNECTED', boxUserId: null }),
    }),
  )

  await page.goto('/login')
  await page.getByLabel('Email').fill('user@example.com')
  await page.getByLabel('Password').fill('password123')
  await page.getByRole('button', { name: 'Log in' }).click()

  await expect(page).toHaveURL(/\/connections$/)
  await expect(page.getByText(/box connection/i)).toBeVisible()
})
