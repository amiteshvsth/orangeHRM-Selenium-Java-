package com.dyad.orangehrm.pages.pim;

import com.dyad.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Every PIM screen shares the same top navigation tabs. */
public abstract class PimBasePage extends BasePage {

    private static final By EMPLOYEE_LIST_TAB = By.xpath("//nav[contains(@class,'oxd-topbar-body-nav')]//a[normalize-space()='Employee List']");
    private static final By ADD_EMPLOYEE_TAB = By.xpath("//nav[contains(@class,'oxd-topbar-body-nav')]//a[normalize-space()='Add Employee']");

    protected PimBasePage(WebDriver driver) {
        super(driver);
    }

    public EmployeeListPage goToEmployeeList() {
        log.info("Opening PIM > Employee List");
        click(EMPLOYEE_LIST_TAB);
        return new EmployeeListPage(driver);
    }

    public AddEmployeePage goToAddEmployee() {
        log.info("Opening PIM > Add Employee");
        click(ADD_EMPLOYEE_TAB);
        return new AddEmployeePage(driver);
    }
}
