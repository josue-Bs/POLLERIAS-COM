const { test, expect } = require('@playwright/test');

const usuarios = {
    empresaA: {
        email: 'admin@eldorado.pe',
        password: '123456'
    },
    empresaB: {
        email: 'dueno@brasareal.pe',
        password: '123456'
    }
};

async function login(page, usuario) {
    await page.goto('/login');

    await page.locator('input[name="username"]').fill(usuario.email);
    await page.locator('input[name="password"]').fill(usuario.password);

    await page.locator('button[type="submit"]').click();

    await expect(page).not.toHaveURL(/\/login\?error/);
    await expect(page).not.toHaveURL(/\/login$/);
}

test.describe('Seguridad multiempresa', () => {

    test('Empresa A y empresa B pueden iniciar sesión independientemente', async ({ browser }) => {
        const contextA = await browser.newContext();
        const contextB = await browser.newContext();

        try {
            const pageA = await contextA.newPage();
            const pageB = await contextB.newPage();

            await login(pageA, usuarios.empresaA);
            await login(pageB, usuarios.empresaB);

            console.log('Empresa A:', await pageA.url());
            console.log('Empresa B:', await pageB.url());

            await expect(pageA).not.toHaveURL(/\/login/);
            await expect(pageB).not.toHaveURL(/\/login/);
        } finally {
            await contextA.close();
            await contextB.close();
        }
    });

    test('Las sesiones de ambas empresas tienen cookies independientes', async ({ browser }) => {
        const contextA = await browser.newContext();
        const contextB = await browser.newContext();

        try {
            const pageA = await contextA.newPage();
            const pageB = await contextB.newPage();

            await login(pageA, usuarios.empresaA);
            await login(pageB, usuarios.empresaB);

            const cookiesA = await contextA.cookies();
            const cookiesB = await contextB.cookies();

            const sessionA = cookiesA.find(c => c.name === 'JSESSIONID');
            const sessionB = cookiesB.find(c => c.name === 'JSESSIONID');

            expect(sessionA).toBeTruthy();
            expect(sessionB).toBeTruthy();
            expect(sessionA.value).not.toBe(sessionB.value);

            console.log('Sesión Empresa A:', sessionA.value);
            console.log('Sesión Empresa B:', sessionB.value);
        } finally {
            await contextA.close();
            await contextB.close();
        }
    });

    test('Empresa A puede acceder a su inventario', async ({ browser }) => {
        const context = await browser.newContext();

        try {
            const page = await context.newPage();

            await login(page, usuarios.empresaA);

            const respuesta = await page.request.get('/inventario');

            expect(respuesta.status()).toBe(200);
        } finally {
            await context.close();
        }
    });

    test('Las rutas protegidas requieren autenticación', async ({ request }) => {
        const rutas = [
            '/dashboard',
            '/admin',
            '/pos',
            '/caja',
            '/inventario',
            '/recetas',
            '/cocina'
        ];

        for (const ruta of rutas) {
            const respuesta = await request.get(ruta, {
                maxRedirects: 0
            });

            expect(
                [302, 303, 401, 403].includes(respuesta.status()),
                `${ruta} permitió acceso sin autenticación`
            ).toBeTruthy();
        }
    });

});
