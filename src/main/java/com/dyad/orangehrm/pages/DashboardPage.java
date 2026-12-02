package com.dyad.orangehrm.pages;

import com.dyad.orangehrm.pages.pim.EmployeeListPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class DashboardPage extends BasePage {

    private static final String DASHBOARD_URL_PART = "/dashboard/index";
    private static final By PAGE_HEADER = By.cssSelector(".oxd-topbar-header-breadcrumb h6");
    private static final By PIM_MENU_ITEM = By.xpath("//a[contains(@class,'oxd-main-menu-item')][.//span[normalize-space()='PIM']]");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    /** Waits for the dashboard URL and returns the header text shown in the top bar. */
    public String getHeaderText() {
        wait.until(ExpectedConditions.urlContains(DASHBOARD_URL_PART));
        return getText(PAGE_HEADER);
    }

    /** Clicking PIM in the side menu opens the Employee List. */
    public EmployeeListPage openPim() {
        log.info("Opening PIM from the side menu");
        click(PIM_MENU_ITEM);
        return new EmployeeListPage(driver);
    }
}
