package com.dyad.orangehrm.listeners;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.dyad.orangehrm.reporting.ExtentManager;
import com.dyad.orangehrm.reporting.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Mirrors TestNG results into the Extent report: one report entry per test method,
 * marked pass, fail (with stack trace and screenshot) or skip. Registered in testng.xml.
 * TestNG calls onTestFailure before the @AfterMethod teardown, so the browser is still open for the screenshot.
 */
public class ExtentTestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(ExtentTestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("=== Starting test: {} ===", result.getMethod().getMethodName());
        ExtentManager.startTest(result.getMethod().getMethodName(), result.getMethod().getDescription());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("=== PASSED: {} ===", result.getMethod().getMethodName());
        ExtentManager.getTest().pass("Test passed");
        ExtentManager.endTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("=== FAILED: {} ===", result.getMethod().getMethodName(), result.getThrowable());
        ExtentManager.getTest().fail(result.getThrowable());
        attachScreenshot();
        ExtentManager.endTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("=== SKIPPED: {} ===", result.getMethod().getMethodName());
        if (ExtentManager.getTest() == null) {
            ExtentManager.startTest(result.getMethod().getMethodName(), result.getMethod().getDescription());
        }
        ExtentManager.getTest().skip(result.getThrowable());
        ExtentManager.endTest();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flush();
        LOG.info("Extent report written to {}", ExtentManager.REPORT_PATH);
    }

    private void attachScreenshot() {
        try {
            ExtentManager.getTest().fail("Screenshot at failure",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(ScreenshotUtil.captureBase64()).build());
            LOG.info("Failure screenshot attached to the report");
        } catch (WebDriverException | IllegalStateException e) {
            LOG.warn("Could not capture failure screenshot: {}", e.getMessage());
        }
    }
}
