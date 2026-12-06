from typing import Optional

from playwright.async_api import Locator, Page, TimeoutError as PlaywrightTimeoutError


class LoginPage:
    def __init__(self, page: Page):
        self.page = page
        self.email = page.locator("//input[@id='login-username']")
        self.password = page.locator("//input[@id='login-password']")
        self.password_toggle = page.locator(
            "//button[@aria-label='Toggle password visibility']"
        )
        self.remember_me = page.locator("//input[@id='checkbox-remember']")
        self.remember_me_label = page.locator(
            "//label[@for='checkbox-remember' and contains(normalize-space(.), 'Remember me')]"
        )
        self.login_button = page.locator("//button[@id='js-login-btn']")
        self.forgot_password = page.locator(
            "//button[@data-qa='juvuwepeyi' and normalize-space(.)='Forgot Password?']"
        )
        self.free_trial = page.locator(
            "//a[@data-qa='bericafeqo' and normalize-space(.)='Start a free trial']"
        )
        self.google_sign_in = page.locator("//button[@id='js-google-signin-btn']")
        self.sso_sign_in = page.locator(
            "//button[@data-qa='dobevozose' and contains(normalize-space(.), 'Sign in using SSO')]"
        )
        self.passkey_sign_in = page.locator(
            "//button[@data-qa='misubumipe' and contains(normalize-space(.), 'Sign in with Passkey')]"
        )
        self.loading_indicator = page.locator(
            "//button[@id='js-login-btn']//span[contains(@class, 'loader')]"
        )
        self.forgot_password_email = page.locator(
            "//input[@id='forgot-password-username']"
        )
        self.forgot_password_submit = page.locator(
            "//form//button[@type='submit'][contains(normalize-space(.), 'Reset Password')]"
        )

    async def navigate(self) -> None:
        try:
            await self.page.goto(
                "https://app.wingify.com/#/login",
                wait_until="domcontentloaded",
            )
        except Exception as exc:
            raise RuntimeError(f"Failed to navigate to the VWO login page: {exc}") from exc

    async def wait_until_ready(self) -> None:
        try:
            await self.email.wait_for(state="visible")
            await self.password.wait_for(state="visible")
            await self.login_button.wait_for(state="visible")
        except PlaywrightTimeoutError as exc:
            raise RuntimeError("VWO login controls did not become visible") from exc

    async def enter_email(self, email: str) -> None:
        try:
            await self.email.fill(email)
        except PlaywrightTimeoutError as exc:
            raise RuntimeError("Email field could not be filled") from exc

    async def enter_password(self, password: str) -> None:
        try:
            await self.password.fill(password)
        except PlaywrightTimeoutError as exc:
            raise RuntimeError("Password field could not be filled") from exc

    async def select_remember_me(self, selected: bool = True) -> None:
        if await self.remember_me.is_checked() != selected:
            await self.remember_me_label.click()

    async def click_login(self) -> None:
        await self.login_button.click()

    async def get_validation_message(self) -> str:
        candidates = [
            "//div[contains(@class, 'error') and normalize-space(.)!='']",
            "//span[contains(@class, 'error') and normalize-space(.)!='']",
            "//p[contains(@class, 'error') and normalize-space(.)!='']",
            "//*[contains(@class, 'text--error') and normalize-space(.)!='']",
            "//*[@role='alert' and normalize-space(.)!='']",
        ]
        for xpath in candidates:
            locator = self.page.locator(xpath)
            if await locator.count():
                text = (await locator.first.text_content() or "").strip()
                if text:
                    return text
        return ""

    async def forgot_password_navigation(self) -> None:
        await self.forgot_password.click()
        await self.forgot_password_email.wait_for(state="visible")

    async def free_trial_navigation(self) -> Optional[str]:
        await self.free_trial.wait_for(state="visible")
        href = await self.free_trial.get_attribute("href")
        return href
