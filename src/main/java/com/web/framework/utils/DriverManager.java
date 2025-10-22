package com.web.framework.utils;

import com.web.framework.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class DriverManager {

    private static final Logger logger = LogManager.getLogger(DriverManager.class);
    private static final ConfigReader config = ConfigReader.getInstance();

    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static final ThreadLocal<String> testNameThread = new ThreadLocal<>();
    private static String buildName = null;

    private DriverManager() {
    }

    /** Get driver instance for current thread */
    public static WebDriver getDriver() {
        if (driver.get() == null) {
            initializeDriver();
        }
        return driver.get();
    }

    /** Initialize driver based on execution mode */
    public static void initializeDriver() {
        if (isDriverInitialized()) return;

        String executionMode = config.getExecutionMode().toLowerCase();
        String browser = config.getBrowser().toLowerCase();

        logger.info("Initializing driver. Mode: {}, Browser: {}", executionMode, browser);
        WebDriver webDriver;

        try {
            switch (executionMode) {
                case "browserstack":
                    webDriver = initializeBrowserStackDriver(browser);
                    break;
                case "remote":
                    webDriver = new RemoteWebDriver(new URL(config.getBrowserStackHubUrl()), getOptions(browser));
                    break;
                case "local":
                default:
                    webDriver = initializeLocalDriver(browser);
            }
        } catch (Exception e) {
            logger.error("Failed to initialize WebDriver: ", e);
            throw new RuntimeException("WebDriver initialization failed", e);
        }

        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeout()));

        if (config.shouldMaximize() && "local".equalsIgnoreCase(executionMode)) {
            try {
                webDriver.manage().window().maximize();
            } catch (Exception e) {
                logger.warn("Could not maximize window: {}", e.getMessage());
            }
        }

        driver.set(webDriver);
        logger.info("Driver initialized successfully for thread {}", Thread.currentThread().getId());
    }

    private static WebDriver initializeLocalDriver(String browser) {
        switch (browser) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver(getChromeOptions());
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                return new FirefoxDriver(getFirefoxOptions());
            case "edge":
                WebDriverManager.edgedriver().setup();
                return new EdgeDriver(getEdgeOptions());
            case "safari":
                return new SafariDriver(getSafariOptions());
            default:
                logger.warn("Invalid browser: {}. Defaulting to Chrome", browser);
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver(getChromeOptions());
        }
    }

    private static WebDriver initializeBrowserStackDriver(String browser) throws MalformedURLException {
        MutableCapabilities options = getOptions(browser);
        setBrowserStackCapabilities(options, browser);
        return new RemoteWebDriver(getBrowserStackUrl(), options);
    }

    private static MutableCapabilities getOptions(String browser) {
        switch (browser) {
            case "chrome":
                return getChromeOptions();
            case "firefox":
                return getFirefoxOptions();
            case "edge":
                return getEdgeOptions();
            case "safari":
                return getSafariOptions();
            default:
                return getChromeOptions();
        }
    }

    private static void setBrowserStackCapabilities(MutableCapabilities options, String browser) {
        options.setCapability("bstack:options", getBrowserStackOptions(browser));
    }

    private static HashMap<String, Object> getBrowserStackOptions(String browser) {
        HashMap<String, Object> bstackOptions = new HashMap<>();
        bstackOptions.put("os", config.getBrowserStackOS(browser));
        bstackOptions.put("osVersion", config.getBrowserStackOSVersion(browser));
        bstackOptions.put("browserVersion", config.getBrowserStackBrowserVersion(browser));
        bstackOptions.put("projectName", config.getBrowserStackProject());
        bstackOptions.put("buildName", generateBuildName(browser));
        bstackOptions.put("sessionName", getTestName());
        bstackOptions.put("debug", config.getBrowserStackDebug());
        bstackOptions.put("networkLogs", config.getBrowserStackNetworkLogs());
        bstackOptions.put("consoleLogs", config.getBrowserStackConsole());
        bstackOptions.put("video", config.getBrowserStackVideo());
        bstackOptions.put("timezone", config.getBrowserStackTimezone());
        return bstackOptions;
    }

    private static URL getBrowserStackUrl() throws MalformedURLException {
        String username = config.getBrowserStackUsername();
        String accessKey = config.getBrowserStackAccessKey();
        String hubUrl = config.getBrowserStackHubUrl();
        String urlString = hubUrl.replace("https://", "https://" + username + ":" + accessKey + "@");
        return new URL(urlString);
    }

    /** --- Browser Option Builders --- */

    private static ChromeOptions getChromeOptions() {
        ChromeOptions options = new ChromeOptions();

        if (config.isHeadless()) {
            options.addArguments("--headless=new");
        }

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("autofill.profile_enabled", false);
        prefs.put("autofill.credit_card_enabled", false);

        options.setExperimentalOption("prefs", prefs);

        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-infobars");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-save-password-bubble");
        options.addArguments("--disable-features=PasswordManagerEnabled,CredentialLeakDetection,AutofillKeyMetadata,AutoFillServerCommunication");
        options.addArguments("--start-maximized");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--remote-allow-origins=*");


        return options;
    }

    private static FirefoxOptions getFirefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        if (config.isHeadless()) {
            options.addArguments("--headless");
        }
        return options;
    }

    private static EdgeOptions getEdgeOptions() {
        EdgeOptions options = new EdgeOptions();
        if (config.isHeadless()) {
            options.addArguments("--headless=new");
        }
        return options;
    }

    private static SafariOptions getSafariOptions() {
        SafariOptions options = new SafariOptions();
        options.setAutomaticInspection(false);
        return options;
    }

    /** --- Utility Methods --- */

    private static String generateBuildName(String browser) {
        if (buildName != null) {
            return buildName;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String buildVersion = config.getBrowserStackBuild().replace(" ", "_");
        String cleanBrowser = browser.substring(0, 1).toUpperCase() + browser.substring(1);

        buildName = String.format("%s_%s_%s", buildVersion, cleanBrowser, timestamp);
        logger.info("Generated build name: {}", buildName);
        return buildName;
    }

    public static void setTestName(String testName) {
        testNameThread.set(testName);
        logger.debug("Test name set: {}", testName);
    }

    public static String getTestName() {
        return testNameThread.get() != null ? testNameThread.get() : "Unnamed_Test";
    }

    public static void clearTestName() {
        testNameThread.remove();
    }

    public static boolean isDriverInitialized() {
        return driver.get() != null;
    }

    public static void quitDriver() {
        if (driver.get() != null) {
            try {
                logger.info("Quitting driver for thread {}", Thread.currentThread().getId());
                driver.get().quit();
            } catch (Exception e) {
                logger.error("Error quitting driver: ", e);
            } finally {
                driver.remove();
                testNameThread.remove();
            }
        }
    }

    public static void tearDownAll() {
        quitDriver();
        buildName = null;
    }
}

