import pytest
import allure

from playwright.async_api import expect
from pages.LoginPage import LoginPage
from utils.test_data import InvalidCredentials


@pytest.mark.asyncio
@allure.title("Invalid email shows no dashboard access")
async def test_invalid_email(page, base_url):
    data = InvalidCredentials()
    login = LoginPage(page)
    await login.navigate()
    await login.enter_email(data.invalid_email)
    await login.enter_password("ValidShapePassword123!")
    await login.click_login()
    await expect(login.email).to_be_visible()
    assert "#/login" in page.url


@pytest.mark.asyncio
@allure.title("Invalid password shows no dashboard access")
async def test_invalid_password(page, base_url):
    data = InvalidCredentials()
    login = LoginPage(page)
    await login.navigate()
    await login.enter_email("qa.invalid@example.invalid")
    await login.enter_password(data.invalid_password)
    await login.click_login()
    await expect(login.password).to_be_visible()
    assert "#/login" in page.url


@pytest.mark.asyncio
@allure.title("Both invalid credentials show no dashboard access")
async def test_both_invalid_credentials(page, base_url):
    data = InvalidCredentials()
    login = LoginPage(page)
    await login.navigate()
    await login.enter_email(data.invalid_email)
    await login.enter_password(data.invalid_password)
    await login.click_login()
    await expect(login.login_button).to_be_visible()
    assert "#/login" in page.url


@pytest.mark.asyncio
@pytest.mark.parametrize(
    ("email", "password"),
    [
        ("", ""),
        ("", "ValidShapePassword123!"),
        ("qa@example.com", ""),
    ],
)
@allure.title("Empty login fields remain on login page")
async def test_empty_login_fields(page, base_url, email, password):
    login = LoginPage(page)
    await login.navigate()
    await login.enter_email(email)
    await login.enter_password(password)
    await login.click_login()
    await expect(login.login_button).to_be_visible()
    assert "#/login" in page.url


@pytest.mark.asyncio
@allure.title("Malformed email format is rejected")
async def test_malformed_email_format(page, base_url):
    data = InvalidCredentials()
    login = LoginPage(page)
    await login.navigate()
    await login.enter_email(data.malformed_email)
    await login.enter_password("ValidShapePassword123!")
    await login.click_login()
    validity = await login.email.evaluate(
        "(element) => ({valid: element.validity.valid, message: element.validationMessage})"
    )
    assert validity["valid"] is False
    assert validity["message"]
