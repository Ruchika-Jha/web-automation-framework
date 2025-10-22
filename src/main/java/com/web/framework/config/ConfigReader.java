package com.web.framework.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {

    private static ConfigReader instance;
    private Properties properties;

    private ConfigReader() {
        properties = new Properties();
        try {
            FileInputStream fis = new FileInputStream("src/main/resources/config.properties");
            properties.load(fis);
            fis.close();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties: " + e.getMessage());
        }
    }

    public static ConfigReader getInstance() {
        if (instance == null) {
            synchronized (ConfigReader.class) {
                if (instance == null) {
                    instance = new ConfigReader();
                }
            }
        }
        return instance;
    }

    public String getBrowser() {
        return System.getProperty("browser", properties.getProperty("browser"));
    }

    public boolean isHeadless() {
        return Boolean.parseBoolean(System.getProperty("headless", properties.getProperty("headless")));
    }

    public boolean shouldMaximize() {
        return Boolean.parseBoolean(properties.getProperty("maximize"));
    }

    public int getImplicitWait() {
        return Integer.parseInt(properties.getProperty("implicit.wait"));
    }

    public int getExplicitWait() {
        return Integer.parseInt(properties.getProperty("explicit.wait"));
    }

    public int getPageLoadTimeout() {
        return Integer.parseInt(properties.getProperty("page.load.timeout"));
    }

    public String getAppUrl() {
        return System.getProperty("app.url", properties.getProperty("app.url"));
    }

    public boolean isScreenshotOnFailure() {
        return Boolean.parseBoolean(properties.getProperty("screenshot.on.failure"));
    }

    public String getReportPath() {
        return properties.getProperty("report.path");
    }

    public String getReportName() {
        return properties.getProperty("report.name");
    }

    public int getRetryCount() {
        return Integer.parseInt(properties.getProperty("retry.count"));
    }

    public int getThreadCount() {
        return Integer.parseInt(System.getProperty("thread.count", properties.getProperty("thread.count")));
    }

    // Execution Mode
    public String getExecutionMode() {
        return System.getProperty("execution.mode", properties.getProperty("execution.mode", "local"));
    }

    // BrowserStack Configuration
    public String getBrowserStackUsername() {
        return System.getenv("BROWSERSTACK_USERNAME") != null ?
               System.getenv("BROWSERSTACK_USERNAME") : properties.getProperty("browserstack.username");
    }

    public String getBrowserStackAccessKey() {
        return System.getenv("BROWSERSTACK_ACCESS_KEY") != null ?
               System.getenv("BROWSERSTACK_ACCESS_KEY") : properties.getProperty("browserstack.access.key");
    }

    public String getBrowserStackHubUrl() {
        return properties.getProperty("browserstack.hub.url");
    }

    public String getBrowserStackProject() {
        return properties.getProperty("browserstack.project");
    }

    public String getBrowserStackBuild() {
        return System.getProperty("browserstack.build", properties.getProperty("browserstack.build"));
    }

    public String getBrowserStackName() {
        return properties.getProperty("browserstack.name");
    }

    public boolean getBrowserStackDebug() {
        return Boolean.parseBoolean(properties.getProperty("browserstack.debug"));
    }

    public boolean getBrowserStackNetworkLogs() {
        return Boolean.parseBoolean(properties.getProperty("browserstack.network.logs"));
    }

    public boolean getBrowserStackVideo() {
        return Boolean.parseBoolean(properties.getProperty("browserstack.video"));
    }

    public String getBrowserStackConsole() {
        return properties.getProperty("browserstack.console");
    }

    public String getBrowserStackTimezone() {
        return properties.getProperty("browserstack.timezone");
    }

    // BrowserStack Browser Configuration
    public String getBrowserStackBrowserName(String browser) {
        return properties.getProperty("browserstack." + browser.toLowerCase() + ".browser");
    }

    public String getBrowserStackBrowserVersion(String browser) {
        return properties.getProperty("browserstack." + browser.toLowerCase() + ".browser.version");
    }

    public String getBrowserStackOS(String browser) {
        return properties.getProperty("browserstack." + browser.toLowerCase() + ".os");
    }

    public String getBrowserStackOSVersion(String browser) {
        return properties.getProperty("browserstack." + browser.toLowerCase() + ".os.version");
    }
}
