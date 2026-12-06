import os
import pytest
from dotenv import load_dotenv
from playwright.async_api import async_playwright

load_dotenv()


@pytest.fixture(scope="session")
def base_url():
    return os.getenv("VWO_BASE_URL", "https://app.wingify.com/#/login")


@pytest.fixture
async def browser_context():
    async with async_playwright() as playwright:
        browser = await playwright.chromium.launch(
            headless=os.getenv("HEADLESS", "true").lower() == "true"
        )
        context = await browser.new_context(
            viewport={"width": 1280, "height": 720},
            reduced_motion="reduce",
        )
        yield context
        await context.close()
        await browser.close()


@pytest.fixture
async def page(browser_context):
    page = await browser_context.new_page()
    yield page
    await page.close()
