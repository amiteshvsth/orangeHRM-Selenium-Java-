package com.dyad.orangehrm.reporting;

import com.dyad.orangehrm.driver.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

/** Captures the current browser window as Base64, so it can be embedded directly in the HTML report. */
public final class ScreenshotUtil {

    private ScreenshotUtil() {
    }

    public static String captureBase64() {
        return ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BASE64);
    }
}
