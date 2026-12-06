const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');

test.describe('BOT ALMACEN', () => {

    test('Debe iniciar sesión y acceder a /inventario', async ({ page }) => {

        const login = new LoginPage(page);

        await login.abrir();

        await login.iniciarSesion('almacen@eldorado.pe', '123456');

        await expect(page).toHaveURL(url => url.pathname === '/inventario', {
            timeout: 15000
        });

        await expect(page.locator('body')).toBeVisible();

        await page.screenshot({
            path: 'tests/e2e/reports/almacen.png',
            fullPage: true
        });

        console.log('BOT ALMACEN: acceso correcto');
    });

});
