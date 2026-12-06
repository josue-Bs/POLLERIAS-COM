const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');

test.describe('BOT PROPIETARIO', () => {

    test('Debe iniciar sesión y acceder al dashboard', async ({ page }) => {

        const correo = process.env.BOT_PROPIETARIO_EMAIL;
        const contrasena = process.env.BOT_PROPIETARIO_PASSWORD;

        expect(correo).toBeTruthy();
        expect(contrasena).toBeTruthy();

        const login = new LoginPage(page);

        await login.abrir();

        await expect(page.locator('input[name="username"]')).toBeVisible();

        await login.iniciarSesion(correo, contrasena);

        await expect(page).toHaveURL(/\/dashboard/, {
            timeout: 15000
        });

        await expect(page.locator('body')).toBeVisible();

        await page.screenshot({
            path: 'tests/e2e/reports/propietario-dashboard.png',
            fullPage: true
        });

        console.log('BOT PROPIETARIO: acceso al dashboard correcto');
    });

});
