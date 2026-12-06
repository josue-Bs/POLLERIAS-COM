const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');

test.describe('BOT CAJERO', () => {
    test('Debe iniciar sesión y acceder al POS', async ({ page }) => {
        const login = new LoginPage(page);

        await login.abrir();
        await login.iniciarSesion('caja@eldorado.pe', '123456');

        await expect(page).toHaveURL(url => url.pathname === '/pos', {
            timeout: 15000
        });

        await expect(page.locator('body')).toBeVisible();

        await page.screenshot({
            path: 'tests/e2e/reports/cajero.png',
            fullPage: true
        });

        console.log('BOT CAJERO: acceso al POS correcto');
    });
});
