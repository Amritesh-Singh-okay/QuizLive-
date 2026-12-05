const assert = require('node:assert/strict');
const { chromium } = require('playwright');

async function checkPractice() {
    const baseUrl = process.env.QUIZLIVE_TEST_URL || 'http://localhost:8080/quizlive/';
    const browser = await chromium.launch({ executablePath: process.env.QUIZLIVE_TEST_BROWSER });
    try {
        const page = await browser.newPage({ viewport: { width: 1280, height: 850 } });
        await page.goto(baseUrl);
        await page.getByRole('heading', { name: 'Core Java Fundamentals' }).waitFor();
        const stack = page.getByRole('button', { name: 'B Stack' });
        await stack.waitFor();

        // A failed request should leave the same question available for another try.
        await page.route('**/api/practice', route => route.abort(), { times: 1 });
        await stack.click();
        await page.getByText('Your answer could not be checked.', { exact: false }).waitFor();
        await stack.click();
        await page.getByRole('button', { name: 'Next question' }).click();
        await page.getByRole('button', { name: 'A doGet' }).click();
        await page.getByText('The answer is C.', { exact: false }).waitFor();
        await page.getByRole('button', { name: 'Next question' }).click();
        await page.getByRole('button', { name: 'D Left join' }).click();
        await page.getByRole('button', { name: 'See my score' }).click();
        await page.getByRole('heading', { name: '2 of 3 correct' }).waitFor();
        await page.getByRole('button', { name: 'Play again' }).click();
        await stack.waitFor();

        await page.locator('.catalog-board').first().click();
        await page.getByRole('heading', { name: 'Live Standings' }).waitFor();
        await page.locator('#quiz-select').waitFor();
        await page.goto(baseUrl);
        await page.setViewportSize({ width: 375, height: 812 });
        assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
        const toggle = page.getByRole('button', { name: 'Toggle navigation' });
        await toggle.click();
        assert.equal(await toggle.getAttribute('aria-expanded'), 'true');
        await page.getByRole('link', { name: 'Sign In', exact: true }).click();
        await page.waitForURL('**/login.jsp');
    } finally {
        await browser.close();
    }
}

checkPractice().catch(error => {
    console.error(error);
    process.exitCode = 1;
});
