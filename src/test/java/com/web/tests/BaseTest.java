package com.web.tests;

import com.web.framework.config.ConfigReader;
import com.web.framework.listeners.TestListener;
import com.web.framework.utils.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;

@Listeners(TestListener.class)
public class BaseTest {

    protected static final Logger logger = LogManager.getLogger(BaseTest.class);
    protected ConfigReader config = ConfigReader.getInstance();

    @BeforeSuite
    public void beforeSuite() {
        logger.info("========================================");
        logger.info("Test Suite Started");
        logger.info("Execution Mode: {}", config.getExecutionMode());
        logger.info("========================================");
    }

    @AfterSuite
    public void afterSuite() {
        logger.info("========================================");
        logger.info("Test Suite Completed");
        logger.info("========================================");
    }

    @BeforeMethod
    public void setUp(Method method) {
        String testName = method.getName();
        logger.info("Test Setup: Initializing WebDriver for test: {}", testName);

        DriverManager.setTestName(testName);
        DriverManager.initializeDriver();
        DriverManager.getDriver().get(config.getAppUrl());
        logger.info("Navigated to: {}", config.getAppUrl());
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        logger.info("Test Teardown: Quitting WebDriver");
        DriverManager.quitDriver();
        DriverManager.clearTestName();
    }
}
