const { defineConfig } = require('@playwright/test');

module.exports = defineConfig({
    testDir: './tests/e2e/bots',
    fullyParallel: false,
    workers: 1,
    timeout: 30000,

    reporter: [
        ['list'],
        ['html', { outputFolder: 'tests/e2e/reports/html', open: 'never' }]
    ],

    use: {
        baseURL: 'http://localhost:8080',
        browserName: 'chromium',
        headless: false,
        screenshot: 'only-on-failure',
        video: 'retain-on-failure',
        trace: 'retain-on-failure'
    }
});
