const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');

test.describe('BOT COCINA', () => {

    test('Debe iniciar sesión y acceder a /cocina', async ({ page }) => {

        const login = new LoginPage(page);

        await login.abrir();

        await login.iniciarSesion('cocina@eldorado.pe', '123456');

        await expect(page).toHaveURL(url => url.pathname === '/cocina', {
            timeout: 15000
        });

        await expect(page.locator('body')).toBeVisible();

        await page.screenshot({
            path: 'tests/e2e/reports/cocina.png',
            fullPage: true
        });

        console.log('BOT COCINA: acceso correcto');
    });

});
