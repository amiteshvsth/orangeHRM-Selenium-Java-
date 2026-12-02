package com.dyad.orangehrm.pages.pim;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class EmployeeListPage extends PimBasePage {

    private static final By EMPLOYEE_ID_INPUT = inputByLabel("Employee Id");
    private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");
    private static final By RESULT_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card");
    private static final By ROW_CELLS = By.cssSelector(".oxd-table-cell");
    private static final By NO_RECORDS_LABEL = By.xpath("//span[normalize-space()='No Records Found']");

    private static final int ID_COLUMN = 1;
    private static final int FIRST_AND_MIDDLE_NAME_COLUMN = 2;
    private static final int LAST_NAME_COLUMN = 3;

    public EmployeeListPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Filters the list by Employee Id and waits until the table has refreshed.
     * The table is refreshed once it shows "No Records Found", or once every row
     * contains the searched Id. The unfiltered list shown before the search meets neither condition.
     */
    public List<EmployeeRow> searchByEmployeeId(String employeeId) {
        log.info("Searching Employee List by Id {}", employeeId);
        type(EMPLOYEE_ID_INPUT, employeeId);
        click(SEARCH_BUTTON);

        wait.until(d -> isNoRecordsShown() || allRowsContainId(employeeId));

        List<EmployeeRow> rows = readRows();
        log.info("Search returned {} row(s)", rows.size());
        return rows;
    }

    public boolean isNoRecordsShown() {
        return !driver.findElements(NO_RECORDS_LABEL).isEmpty();
    }

    private boolean allRowsContainId(String employeeId) {
        List<EmployeeRow> rows = readRows();
        return !rows.isEmpty() && rows.stream().allMatch(row -> row.id().contains(employeeId));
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

    /** One row of the Employee List results table. */
    public record EmployeeRow(String id, String firstAndMiddleName, String lastName) {
    }
}
