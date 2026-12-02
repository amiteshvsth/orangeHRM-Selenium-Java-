# OrangeHRM Employee Lifecycle Automation

Automated UI tests for **Scenario 2: HRMS Employee Lifecycle** of the Dyad Technologies QA Automation assessment.

The suite logs in to the [OrangeHRM demo site](https://opensource-demo.orangehrmlive.com/) as Admin. It then creates, searches, updates and deletes an employee, and verifies the generated Employee Id and the post-deletion search.

## Tech stack

| Tool | Purpose |
|---|---|
| Java 17+ | Language |
| Selenium WebDriver 4 | Browser automation. Selenium Manager downloads the matching driver binary, so no manual chromedriver setup is needed. |
| TestNG | Test runner and assertions |
| Maven | Build and dependency management |
| ExtentReports 5 | HTML execution report with failure screenshots |
| Log4j2 | Structured logging to the console and a log file |

## Prerequisites

- JDK 17 or newer, with `JAVA_HOME` set
- Maven 3.8 or newer on the `PATH`. IntelliJ IDEA's bundled Maven also works.
- Google Chrome. Firefox and Edge are also supported through configuration.
- Internet access to the public demo site

## How to run

Clone the repository and run the full suite from the project root:

```bash
git clone https://github.com/amiteshvsth/orangeHRM-Selenium-Java-.git
cd orangeHRM-Selenium-Java-
mvn clean test
```

Common variations:

```bash
# Run without opening a browser window
mvn clean test -Dheadless=true

# Run on another browser
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=edge

# Run a single test class
mvn clean test -Dtest=EmployeeLifecycleTest
```

From IntelliJ, right-click `testng.xml` and choose **Run**.

## Configuration

Settings live in `src/main/resources/config.properties`. Any key can be overridden on the command line with `-Dkey=value`.

| Key | Default | Meaning |
|---|---|---|
| `base.url` | demo site URL | Application under test |
| `browser` | `chrome` | `chrome`, `firefox` or `edge` |
| `headless` | `false` | Run the browser without a window |
| `explicit.wait.seconds` | `20` | Maximum time each explicit wait polls for a condition |
| `page.load.timeout.seconds` | `60` | Maximum time for a page load |
| `admin.username` / `admin.password` | `Admin` / `admin123` | Public demo credentials shown on the OrangeHRM login page |

## Reports and logs

After a run:

| Output | Location |
|---|---|
| Extent HTML report | `reports/extent-report.html` |
| Execution log | `logs/automation.log` |
| TestNG / Surefire results | `target/surefire-reports/` |

The Extent report shows each scenario step, the generated Employee Id, and pass or fail status. A failed test also gets the stack trace and a screenshot of the browser at the moment of failure. The screenshot is embedded in the HTML, so the report is a single shareable file.

## Project structure

```
src/main/java/com/dyad/orangehrm
├── config/ConfigReader.java           Reads config.properties with -D overrides
├── driver/DriverFactory.java          Creates one WebDriver per thread
├── data/
│   ├── Employee.java                  First, middle and last name of an employee
│   └── EmployeeDataFactory.java       Unique names per run
├── pages/
│   ├── BasePage.java                  Explicit-wait wrappers shared by all pages
│   ├── LoginPage.java
│   ├── DashboardPage.java
│   └── pim/
│       ├── PimBasePage.java           Employee List and Add Employee tabs
│       ├── AddEmployeePage.java
│       ├── PersonalDetailsPage.java
│       └── EmployeeListPage.java
└── reporting/
    ├── ExtentManager.java             The Extent report and current test entry
    └── ScreenshotUtil.java            Base64 screenshot of the browser

src/test/java/com/dyad/orangehrm
├── base/BaseTest.java                 Opens and closes the browser per test
├── listeners/ExtentTestListener.java  Writes TestNG results into the report
└── tests/
    ├── LoginTest.java
    └── EmployeeLifecycleTest.java     The full scenario
```

## Scenario coverage

All of this is in `EmployeeLifecycleTest`. Each step is logged to the report.

| Step | Action | Assertions |
|---|---|---|
| 1 | Login as Admin | Login lands on the PIM module through the side menu |
| 2 | Create employee | The Employee Id is read from the form, not typed in, and is numeric. The saved profile shows the entered names and the same Id. |
| 3 | Search employee | Searching by that Id returns exactly one row with the right Id and names |
| 4 | Update employee details | The middle and last name are changed and saved, and "Successfully Updated" appears |
| 5 | Verify update | The profile and a fresh search both show the new names |
| 6 | Delete employee | The deletion is confirmed in the dialog, "Successfully Deleted" appears, and the row leaves the table |
| 7 | Search after deletion | A freshly opened Employee List is searched by the deleted Id. The search returns no rows and shows "No Records Found". |

**Validation 1, dynamic Employee Id.** This is covered in steps 2 and 3. The test never hardcodes an Id. It captures the value OrangeHRM generates and uses it for every later step.

**Validation 2, no records after deletion.** This is covered in step 7.

`LoginTest` separately checks that the Admin login reaches the Dashboard.

## Design decisions

- **Page Object Model.** Locators and page actions live in page classes. Tests contain only the scenario flow and assertions. Page methods return the next page object, so the test reads as a chain of user actions.
- **No `Thread.sleep()`.** Every interaction goes through `WebDriverWait`. The waits cover visible or clickable elements, the OrangeHRM loading spinner, success toasts, and input values the app fills in later.
- **Waiting for search results.** After clicking Search, the test waits until every row has the searched Id or "No Records Found" appears. The unfiltered list shown before the search meets neither condition, so the wait can't finish early on stale data.
- **Waiting for the first table load.** The Employee List loads all employees when it opens. If Search is clicked before that finishes, the late unfiltered response can overwrite the filtered one. The search therefore waits for the record count to appear and the table spinner to disappear first.
- **A fresh page for the post-delete search.** Right after a delete, the table already shows "No Records Found" because the Id filter is still applied. Step 7 reopens the Employee List, so the assertion checks a real new search and not the leftover state.
- **Tab navigation waits for the new page.** The PIM tabs are plain links. After clicking one, the test waits for the old page to go stale, so later waits can't match elements on the page being left.
- **Label-based locators.** OrangeHRM inputs have no stable ids, so inputs such as Employee Id are found through the label above them.
- **Clearing inputs.** Inputs are cleared with select-all and delete instead of `clear()`. The Vue components in OrangeHRM don't always register `clear()`.
- **One test for the lifecycle.** Each step depends on the record created by the step before it. Splitting the steps into dependent test methods would share state between tests and would break with a fresh browser per test.
- **Failure screenshots in the listener.** TestNG calls `onTestFailure` before the `@AfterMethod` teardown, so the browser is still open when the screenshot is taken.

## Assumptions

- **Shared demo site.** The demo site is public and shared, and other users change its data. Each run therefore creates its own employee with randomly generated names and deletes it at the end.
- **The update scope.** "Update employee details" is interpreted as changing the employee's middle and last name in Personal Details. Those fields can then be checked in both the profile and the Employee List.
- **Exact Id search.** The Employee List search by Employee Id is an exact match on the demo site. Searching "06" returns nothing even when employee "0601" exists. The post-delete check relies on this.
- **Generated Id format.** OrangeHRM generates numeric Ids, for example `0755`, so the format check is "digits only".
- **Failed runs can leave data behind.** If a run fails before step 6, its employee stays on the demo site. The demo site resets its data periodically.
