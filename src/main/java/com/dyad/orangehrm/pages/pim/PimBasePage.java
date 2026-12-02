package com.dyad.orangehrm.pages.pim;

import com.dyad.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Every PIM screen shares the same top navigation tabs. */
public abstract class PimBasePage extends BasePage {

    private static final By EMPLOYEE_LIST_TAB = By.xpath("//nav[contains(@class,'oxd-topbar-body-nav')]//a[normalize-space()='Employee List']");
    private static final By ADD_EMPLOYEE_TAB = By.xpath("//nav[contains(@class,'oxd-topbar-body-nav')]//a[normalize-space()='Add Employee']");
    private static final By PAGE_ROOT = By.tagName("html");

    protected PimBasePage(WebDriver driver) {
        super(driver);
    }

    public EmployeeListPage goToEmployeeList() {
        log.info("Opening PIM > Employee List");
        clickTabAndWaitForNewPage(EMPLOYEE_LIST_TAB);
        return new EmployeeListPage(driver);
    }

    public AddEmployeePage goToAddEmployee() {
        log.info("Opening PIM > Add Employee");
        clickTabAndWaitForNewPage(ADD_EMPLOYEE_TAB);
        return new AddEmployeePage(driver);
    }

    /**
     * The tabs are plain links that load a new page. Waiting for the old page's root element
     * to go stale guarantees later waits look at the new page, even when the URL does not change.
     */
    private void clickTabAndWaitForNewPage(By tab) {
        WebElement oldPage = driver.findElement(PAGE_ROOT);
        click(tab);
        wait.until(ExpectedConditions.stalenessOf(oldPage));
    }
}
