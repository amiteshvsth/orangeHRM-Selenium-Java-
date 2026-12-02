package com.dyad.orangehrm.pages.pim;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class EmployeeListPage extends PimBasePage {

    private static final By EMPLOYEE_ID_INPUT = inputByLabel("Employee Id");
    private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");
    private static final By RESULT_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card");
    private static final By ROW_CELLS = By.cssSelector(".oxd-table-cell");
    private static final By NO_RECORDS_LABEL = By.xpath("//span[normalize-space()='No Records Found']");
    private static final By RECORD_COUNT_LABEL = By.xpath("//span[contains(normalize-space(),'Record') and contains(normalize-space(),'Found')]");
    private static final By TABLE_LOADER = By.cssSelector(".oxd-table-loader");
    private static final By CONFIRM_DELETE_BUTTON = By.xpath("//div[@role='document']//button[normalize-space()='Yes, Delete']");

    private static final int ID_COLUMN = 1;
    private static final int FIRST_AND_MIDDLE_NAME_COLUMN = 2;
    private static final int LAST_NAME_COLUMN = 3;

    public EmployeeListPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Filters the list by Employee Id (an exact match in OrangeHRM) and waits until the table has refreshed.
     * The table is refreshed once it shows "No Records Found", or once every row has the searched Id.
     * The unfiltered list shown before the search meets neither condition.
     */
    public List<EmployeeRow> searchByEmployeeId(String employeeId) {
        log.info("Searching Employee List by Id {}", employeeId);
        waitForInitialTableLoad();
        type(EMPLOYEE_ID_INPUT, employeeId);
        click(SEARCH_BUTTON);

        wait.until(d -> isNoRecordsShown() || allRowsHaveId(employeeId));

        List<EmployeeRow> rows = readRows();
        log.info("Search returned {} row(s)", rows.size());
        return rows;
    }

    public boolean isNoRecordsShown() {
        return !driver.findElements(NO_RECORDS_LABEL).isEmpty();
    }

    /** Opens the employee's profile by clicking their row in the current search results. */
    public PersonalDetailsPage openEmployee(String employeeId) {
        log.info("Opening profile of employee {}", employeeId);
        click(rowWithId(employeeId));
        return new PersonalDetailsPage(driver);
    }

    /**
     * Clicks the row's trash icon, confirms the dialog, then waits for the success message
     * and for the row to leave the table, so a later search cannot read the stale row.
     */
    public void deleteEmployee(String employeeId) {
        log.info("Deleting employee {}", employeeId);
        click(By.xpath(rowXpath(employeeId) + "//button[.//i[contains(@class,'bi-trash')]]"));
        click(CONFIRM_DELETE_BUTTON);
        waitForSuccessToast("Successfully Deleted");
        wait.until(ExpectedConditions.invisibilityOfElementLocated(rowWithId(employeeId)));
    }

    /**
     * The page loads the full employee list when it opens. If Search is clicked before that
     * request finishes, the late unfiltered response can overwrite the filtered one.
     * The record count label appears once the load is done, and the spinner disappears.
     */
    private void waitForInitialTableLoad() {
        waitForVisible(RECORD_COUNT_LABEL);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(TABLE_LOADER));
    }

    private boolean allRowsHaveId(String employeeId) {
        List<EmployeeRow> rows = readRows();
        return !rows.isEmpty() && rows.stream().allMatch(row -> row.id().equals(employeeId));
    }

    private List<EmployeeRow> readRows() {
        return driver.findElements(RESULT_ROWS).stream().map(this::toRow).toList();
    }

    private EmployeeRow toRow(WebElement row) {
        List<WebElement> cells = row.findElements(ROW_CELLS);
        return new EmployeeRow(
                cells.get(ID_COLUMN).getText().trim(),
                cells.get(FIRST_AND_MIDDLE_NAME_COLUMN).getText().trim(),
                cells.get(LAST_NAME_COLUMN).getText().trim());
    }

    private static By rowWithId(String employeeId) {
        return By.xpath(rowXpath(employeeId));
    }

    private static String rowXpath(String employeeId) {
        return "//div[contains(@class,'oxd-table-card')]"
                + "[.//div[contains(@class,'oxd-table-cell')][2][normalize-space()='" + employeeId + "']]";
    }

    /** One row of the Employee List results table. */
    public record EmployeeRow(String id, String firstAndMiddleName, String lastName) {
    }
}
