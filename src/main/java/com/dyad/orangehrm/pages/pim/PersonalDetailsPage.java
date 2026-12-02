package com.dyad.orangehrm.pages.pim;

import com.dyad.orangehrm.data.Employee;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The employee profile screen OrangeHRM opens right after an employee is saved. */
public class PersonalDetailsPage extends PimBasePage {

    private static final By FIRST_NAME_INPUT = By.name("firstName");
    private static final By MIDDLE_NAME_INPUT = By.name("middleName");
    private static final By LAST_NAME_INPUT = By.name("lastName");
    private static final By EMPLOYEE_ID_INPUT = inputByLabel("Employee Id");

    public PersonalDetailsPage(WebDriver driver) {
        super(driver);
    }

    /** The form is populated asynchronously, so wait for the first name before reading anything. */
    public Employee getEmployeeName() {
        String firstName = waitForInputValue(FIRST_NAME_INPUT);
        return new Employee(firstName, getInputValue(MIDDLE_NAME_INPUT), getInputValue(LAST_NAME_INPUT));
    }

    public String getEmployeeId() {
        return waitForInputValue(EMPLOYEE_ID_INPUT);
    }
}
