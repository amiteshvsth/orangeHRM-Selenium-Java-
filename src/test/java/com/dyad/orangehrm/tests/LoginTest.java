package com.dyad.orangehrm.tests;

import com.dyad.orangehrm.base.BaseTest;
import com.dyad.orangehrm.config.ConfigReader;
import com.dyad.orangehrm.pages.DashboardPage;
import com.dyad.orangehrm.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(description = "Admin can log in and lands on the Dashboard")
    public void adminCanLogin() {
        DashboardPage dashboard = new LoginPage(driver())
                .loginAs(ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));

        Assert.assertEquals(dashboard.getHeaderText(), "Dashboard",
                "Dashboard header should be shown after a successful admin login");
    }
}
