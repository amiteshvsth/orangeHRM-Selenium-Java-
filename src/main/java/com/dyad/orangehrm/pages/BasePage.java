package com.dyad.orangehrm.pages;

import com.dyad.orangehrm.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Parent of every page object. Wraps the common Selenium actions
 * so each one waits explicitly for the element to be ready before using it.
 */
public abstract class BasePage {

    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Logger log = LogManager.getLogger(getClass());

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        waitForFormLoaderToDisappear();
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /**
     * OrangeHRM inputs are Vue components, and WebElement.clear() does not always
     * update the bound model. Selecting all text and deleting it behaves like a real user.
     */
    protected void type(By locator, String text) {
        WebElement input = waitForVisible(locator);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        input.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    /** OrangeHRM shows a spinner overlay while a form loads or saves; it blocks clicks until it is gone. */
    protected void waitForFormLoaderToDisappear() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(FORM_LOADER));
    }
}
