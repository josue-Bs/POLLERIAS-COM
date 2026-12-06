const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');

test.describe('BOT ADMINISTRADOR', () => {

    test('Debe iniciar sesión y acceder a /dashboard', async ({ page }) => {

        const login = new LoginPage(page);

        await login.abrir();

        await login.iniciarSesion('admin@eldorado.pe', '123456');

        await expect(page).toHaveURL(url => url.pathname === '/dashboard', {
            timeout: 15000
        });

        await expect(page.locator('body')).toBeVisible();

        await page.screenshot({
            path: 'tests/e2e/reports/administrador.png',
            fullPage: true
        });

        console.log('BOT ADMINISTRADOR: acceso correcto');
    });

});
