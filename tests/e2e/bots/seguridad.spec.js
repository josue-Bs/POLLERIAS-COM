const { test, expect } = require('@playwright/test');
const { LoginPage } = require('../pages/LoginPage');

async function verificarBloqueo(page, correo, ruta) {
    const login = new LoginPage(page);

    await login.abrir();
    await login.iniciarSesion(correo, '123456');

    const respuesta = await page.goto(ruta);

    expect(respuesta.status()).toBe(403);

    console.log(`ACCESO BLOQUEADO: ${correo} -> ${ruta}`);
}

test.describe('SEGURIDAD - CONTROL DE ACCESOS', () => {

    test('CAJERO no debe acceder a Inventario', async ({ page }) => {
        await verificarBloqueo(
            page,
            'caja@eldorado.pe',
            '/inventario'
        );
    });

    test('MOZO no debe acceder al Dashboard', async ({ page }) => {
        await verificarBloqueo(
            page,
            'mozo@eldorado.pe',
            '/dashboard'
        );
    });

    test('COCINA no debe acceder al POS', async ({ page }) => {
        await verificarBloqueo(
            page,
            'cocina@eldorado.pe',
            '/pos'
        );
    });

    test('ALMACEN no debe acceder a Caja', async ({ page }) => {
        await verificarBloqueo(
            page,
            'almacen@eldorado.pe',
            '/caja'
        );
    });

});
