import os
import allure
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
async def page(browser_context, request):
    page = await browser_context.new_page()
    yield page
    if getattr(request.node, "rep_call", None) is not None and request.node.rep_call.failed:
        try:
            screenshot = await page.screenshot(full_page=True)
            allure.attach(
                screenshot,
                name="failure-screenshot",
                attachment_type=allure.attachment_type.PNG,
            )
        except Exception:
            pass
    await page.close()


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    report = outcome.get_result()
    setattr(item, "rep_" + report.when, report)
