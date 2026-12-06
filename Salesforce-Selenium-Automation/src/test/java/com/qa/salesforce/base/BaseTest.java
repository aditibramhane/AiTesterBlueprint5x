package com.qa.salesforce.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import io.qameta.allure.Attachment;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

public class BaseTest {
    protected WebDriver driver;

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        String browser = valueOrDefault("BROWSER", "chrome").toLowerCase();
        switch (browser) {
            case "firefox" -> WebDriverManager.firefoxdriver().setup();
            case "edge" -> WebDriverManager.edgedriver().setup();
            default -> WebDriverManager.chromedriver().setup();
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        try {
            String browser = valueOrDefault("BROWSER", "chrome").toLowerCase();
            boolean headless = Boolean.parseBoolean(valueOrDefault("HEADLESS", "false"));

            if ("firefox".equals(browser)) {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                driver = new FirefoxDriver(options);
            } else if ("edge".equals(browser)) {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                driver = new EdgeDriver(options);
            } else {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--window-size=1920,1080");
                driver = new ChromeDriver(options);
            }

            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            driver.manage().window().maximize();
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Failed to initialize browser: " + exception.getMessage(), exception);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result != null && result.getStatus() == ITestResult.FAILURE && driver != null) {
            attachScreenshot();
            attachPageDiagnostics();
        }
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException exception) {
                throw new IllegalStateException("Failed to close browser cleanly.", exception);
            } finally {
                driver = null;
            }
        }
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
    }

    protected String salesforceUrl() {
        return valueOrDefault("SALESFORCE_URL", "https://login.salesforce.com/?locale=in");
    }

    protected String valueOrDefault(String name, String defaultValue) {
        String systemValue = System.getProperty(name);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue;
        }
        String environmentValue = System.getenv(name);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }
        return defaultValue;
    }

    @Attachment(value = "Failure Screenshot", type = "image/png")
    private byte[] attachScreenshot() {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    @Attachment(value = "Page Diagnostics", type = "text/plain")
    private String attachPageDiagnostics() {
        return "URL: " + driver.getCurrentUrl() + System.lineSeparator()
                + "Title: " + driver.getTitle();
    }
}
