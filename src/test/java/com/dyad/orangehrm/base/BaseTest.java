package com.dyad.orangehrm.base;

import com.aventstack.extentreports.ExtentTest;
import com.dyad.orangehrm.config.ConfigReader;
import com.dyad.orangehrm.driver.DriverFactory;
import com.dyad.orangehrm.reporting.ExtentManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Common setup and teardown for every test class:
 * opens a fresh browser on the application URL before each test and closes it afterwards.
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
        String baseUrl = ConfigReader.get("base.url");
        log.info("Navigating to {}", baseUrl);
        driver().get(baseUrl);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }

    /** Logs a scenario step to both the log file and the Extent report. */
    protected void step(String message) {
        log.info(message);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.info(message);
        }
    }
}
