package com.dyad.orangehrm.pages;

import com.dyad.orangehrm.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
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
        this.wait.ignoring(StaleElementReferenceException.class);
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

    /** Reads the current value of an input, which getText() cannot return. */
    protected String getInputValue(By locator) {
        String value = waitForVisible(locator).getDomProperty("value");
        return value == null ? "" : value.trim();
    }

    /** Some inputs are filled in by the app after the page renders, so wait until they hold a value. */
    protected String waitForInputValue(By locator) {
        wait.until(d -> !getInputValue(locator).isEmpty());
        return getInputValue(locator);
    }

    /** OrangeHRM inputs have no stable id, so they are located through the label shown above them. */
    protected static By inputByLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']"
                + "/ancestor::div[contains(@class,'oxd-input-group')]//input");
    }

    /** Waits for the green toast OrangeHRM shows after a successful save, update or delete. */
    protected void waitForSuccessToast(String message) {
        waitForVisible(By.xpath("//div[contains(@class,'oxd-toast--success')]//p[normalize-space()='" + message + "']"));
        log.info("Application confirmed: {}", message);
    }

    /** OrangeHRM shows a spinner overlay while a form loads or saves; it blocks clicks until it is gone. */
    protected void waitForFormLoaderToDisappear() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(FORM_LOADER));
    }
}
