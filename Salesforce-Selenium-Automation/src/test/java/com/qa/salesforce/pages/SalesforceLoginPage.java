package com.qa.salesforce.pages;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SalesforceLoginPage {
    private static final String USERNAME_XPATH = "//input[@id='username']";
    private static final String PASSWORD_XPATH = "//input[@id='password']";
    private static final String LOGIN_XPATH = "//input[@id='Login']";
    private static final String REMEMBER_ME_XPATH = "//input[@id='rememberUn']";
    private static final String FORGOT_PASSWORD_XPATH = "//a[@id='forgot_password']";
    private static final String FREE_TRIAL_XPATH = "//a[@id='signup_link']";
    private static final String ERROR_XPATH = "//div[@id='error']";

    private final WebDriver driver;
    private final WebDriverWait wait;

    @FindBy(xpath = "//input[@id='username']")
    private WebElement username;

    @FindBy(xpath = "//input[@id='password']")
    private WebElement password;

    @FindBy(xpath = "//input[@id='Login']")
    private WebElement loginButton;

    @FindBy(xpath = "//input[@id='rememberUn']")
    private WebElement rememberMe;

    @FindBy(xpath = "//a[@id='forgot_password']")
    private WebElement forgotPassword;

    @FindBy(xpath = "//a[@id='signup_link']")
    private WebElement freeTrial;

    public SalesforceLoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    public void open(String url) {
        try {
            driver.get(url);
            wait.until(ExpectedConditions.titleContains("Salesforce"));
            wait.until(driver -> visibleLocator(USERNAME_XPATH));
        } catch (TimeoutException exception) {
            throw new IllegalStateException("Timed out while loading Salesforce login page: " + url, exception);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Failed to navigate to Salesforce login page: " + url, exception);
        }
    }

    public boolean isLoginPageVisible() {
        try {
            return wait.until(driver -> visibleLocator(USERNAME_XPATH)) != null
                    && wait.until(driver -> visibleLocator(PASSWORD_XPATH)) != null
                    && wait.until(driver -> visibleLocator(LOGIN_XPATH)) != null;
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public void enterUsername(String value) {
        WebElement field = wait.until(driver -> visibleLocator(USERNAME_XPATH));
        field.clear();
        field.sendKeys(value);
    }

    public void enterPassword(String value) {
        WebElement field = wait.until(driver -> visibleLocator(PASSWORD_XPATH));
        field.clear();
        field.sendKeys(value);
    }

    public void setRememberMe(boolean selected) {
        WebElement checkbox = wait.until(driver -> clickableLocator(REMEMBER_ME_XPATH));
        if (checkbox.isSelected() != selected) {
            checkbox.click();
        }
    }

    public boolean isRememberMeSelected() {
        return wait.until(driver -> visibleLocator(REMEMBER_ME_XPATH)).isSelected();
    }

    public void submit() {
        wait.until(driver -> clickableLocator(LOGIN_XPATH)).click();
    }

    public void login(String usernameValue, String passwordValue) {
        enterUsername(usernameValue);
        enterPassword(passwordValue);
        submit();
    }

    public boolean waitForAuthenticationError() {
        try {
            WebElement error = wait.until(driver -> visibleLocator(ERROR_XPATH));
            String text = error.getText();
            return error.isDisplayed() && text != null && !text.trim().isEmpty();
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public String getAuthenticationErrorText() {
        try {
            WebElement error = wait.until(driver -> visibleLocator(ERROR_XPATH));
            return error.getText();
        } catch (TimeoutException exception) {
            throw new IllegalStateException("Authentication error was not displayed within the timeout.", exception);
        }
    }

    public boolean isPasswordMasked() {
        return "password".equals(wait.until(driver -> visibleLocator(PASSWORD_XPATH)).getAttribute("type"));
    }

    public boolean clickForgotPasswordAndVerifyNavigation() {
        try {
            String originalUrl = driver.getCurrentUrl();
            wait.until(driver -> clickableLocator(FORGOT_PASSWORD_XPATH)).click();
            wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(originalUrl)));
            return !driver.getCurrentUrl().equals(originalUrl);
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public boolean clickFreeTrialAndVerifyNavigation() {
        try {
            String originalUrl = driver.getCurrentUrl();
            wait.until(driver -> clickableLocator(FREE_TRIAL_XPATH)).click();
            wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(originalUrl)));
            return !driver.getCurrentUrl().equals(originalUrl);
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public void waitForNavigationAwayFrom(String loginUrl) {
        wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(loginUrl)));
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getUsernameValue() {
        return wait.until(driver -> visibleLocator(USERNAME_XPATH)).getAttribute("value");
    }

    private WebElement visibleLocator(String xpath) {
        try {
            WebElement element = findElement(xpath);
            return element != null && element.isDisplayed() ? element : null;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private WebElement clickableLocator(String xpath) {
        try {
            WebElement element = findElement(xpath);
            return element != null && element.isDisplayed() && element.isEnabled() ? element : null;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private WebElement findElement(String xpath) {
        try {
            List<WebElement> directMatches = driver.findElements(By.xpath(xpath));
            if (!directMatches.isEmpty()) {
                return directMatches.get(0);
            }
        } catch (RuntimeException ignored) {
        }

        Deque<SearchContext> contexts = new ArrayDeque<>();
        contexts.add(driver);
        for (WebElement host : driver.findElements(By.xpath("//*"))) {
            try {
                contexts.add(host.getShadowRoot());
            } catch (RuntimeException ignored) {
            }
        }

        String relativeXPath = xpath.startsWith("//") ? "." + xpath : xpath;
        while (!contexts.isEmpty()) {
            SearchContext context = contexts.removeFirst();
            try {
                List<WebElement> matches = context.findElements(By.xpath(relativeXPath));
                if (!matches.isEmpty()) {
                    return matches.get(0);
                }
                for (WebElement element : context.findElements(By.xpath(".//*"))) {
                    try {
                        contexts.add(element.getShadowRoot());
                    } catch (RuntimeException ignored) {
                    }
                }
            } catch (RuntimeException ignored) {
            }
        }
        return null;
    }
}
