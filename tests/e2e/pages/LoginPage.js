class LoginPage {
    constructor(page) {
        this.page = page;
        this.email = page.locator('input[name="username"]');
        this.password = page.locator('input[name="password"]');
        this.submit = page.locator('button[type="submit"]');
    }

    async abrir() {
        await this.page.goto('/login');
    }

    async iniciarSesion(correo, contrasena) {
        await this.email.fill(correo);
        await this.password.fill(contrasena);
        await this.submit.click();
    }
}

module.exports = { LoginPage };
