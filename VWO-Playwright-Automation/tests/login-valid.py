import os
import pytest
import allure

from playwright.async_api import expect
from pages.LoginPage import LoginPage
from utils.test_data import valid_credentials


@pytest.mark.asyncio
@allure.title("Verify VWO login page navigation and visibility")
async def test_login_page_navigation_and_visibility(page, base_url):
    login = LoginPage(page)
    await login.navigate()
    assert page.url.startswith("https://app.wingify.com/")
    await login.wait_until_ready()
    await expect(login.email).to_be_visible()
    await expect(login.password).to_be_visible()
    await expect(login.login_button).to_be_visible()


@pytest.mark.asyncio
@allure.title("Verify email field functionality")
async def test_email_field_functionality(page, base_url):
    login = LoginPage(page)
    await login.navigate()
    await login.enter_email("qa@example.com")
    await expect(login.email).to_have_value("qa@example.com")


@pytest.mark.asyncio
@allure.title("Verify password field functionality and masking")
async def test_password_field_functionality_and_masking(page, base_url):
    login = LoginPage(page)
    await login.navigate()
    await login.enter_password("QaSecret123!")
    await expect(login.password).to_have_attribute("type", "password")
    await expect(login.password).to_have_value("QaSecret123!")


@pytest.mark.asyncio
@allure.title("Verify Remember Me selection behavior")
async def test_remember_me_selection(page, base_url):
    login = LoginPage(page)
    await login.navigate()
    await login.select_remember_me(True)
    await expect(login.remember_me).to_be_checked()
    await login.select_remember_me(False)
    await expect(login.remember_me).not_to_be_checked()


@pytest.mark.asyncio
@allure.title("Verify Forgot Password navigation")
async def test_forgot_password_navigation(page, base_url):
    login = LoginPage(page)
    await login.navigate()
    await login.forgot_password_navigation()
    await expect(login.forgot_password_email).to_be_visible()


@pytest.mark.asyncio
@allure.title("Verify free trial registration link")
async def test_free_trial_link(page, base_url):
    login = LoginPage(page)
    await login.navigate()
    href = await login.free_trial_navigation()
    await expect(login.free_trial).to_be_visible()
    assert href and "/free-trial/" in href


@pytest.mark.asyncio
@allure.title("Verify successful login and authenticated dashboard navigation")
async def test_valid_login_and_dashboard_navigation(page, base_url):
    credentials = valid_credentials()
    if credentials is None:
        pytest.skip(
            "Requires VWO_VALID_EMAIL and VWO_VALID_PASSWORD test credentials"
        )

    email, password = credentials
    login = LoginPage(page)
    await login.navigate()
    await login.enter_email(email)
    await login.enter_password(password)
    await login.click_login()

    await page.wait_for_url(
        lambda url: "#/login" not in url,
        wait_until="domcontentloaded",
        timeout=30000,
    )
    assert "/#/dashboard" in page.url or "/#/welcome" in page.url
