package com.dyad.orangehrm.pages.pim;

import com.dyad.orangehrm.data.Employee;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The employee profile screen, opened after saving a new employee or by clicking them in the Employee List. */
public class PersonalDetailsPage extends PimBasePage {

    private static final By FIRST_NAME_INPUT = By.name("firstName");
    private static final By MIDDLE_NAME_INPUT = By.name("middleName");
    private static final By LAST_NAME_INPUT = By.name("lastName");
    private static final By EMPLOYEE_ID_INPUT = inputByLabel("Employee Id");
    private static final By PERSONAL_DETAILS_SAVE_BUTTON =
            By.xpath("//h6[normalize-space()='Personal Details']/following::button[@type='submit'][1]");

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

    /**
     * Replaces the employee's names and saves the Personal Details section.
     * Waits for the form to load first, otherwise the app's own data load would overwrite the typed values.
     */
    public PersonalDetailsPage updateName(Employee updated) {
        log.info("Updating employee name to {} {} {}", updated.firstName(), updated.middleName(), updated.lastName());
        waitForInputValue(FIRST_NAME_INPUT);
        type(FIRST_NAME_INPUT, updated.firstName());
        type(MIDDLE_NAME_INPUT, updated.middleName());
        type(LAST_NAME_INPUT, updated.lastName());
        click(PERSONAL_DETAILS_SAVE_BUTTON);
        waitForSuccessToast("Successfully Updated");
        return this;
    }
}
