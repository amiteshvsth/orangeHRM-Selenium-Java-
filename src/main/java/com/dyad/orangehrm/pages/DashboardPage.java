package com.dyad.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class DashboardPage extends BasePage {

    private static final String DASHBOARD_URL_PART = "/dashboard/index";
    private static final By PAGE_HEADER = By.cssSelector(".oxd-topbar-header-breadcrumb h6");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    /** Waits for the dashboard URL and returns the header text shown in the top bar. */
    public String getHeaderText() {
        wait.until(ExpectedConditions.urlContains(DASHBOARD_URL_PART));
        return getText(PAGE_HEADER);
    }
}
