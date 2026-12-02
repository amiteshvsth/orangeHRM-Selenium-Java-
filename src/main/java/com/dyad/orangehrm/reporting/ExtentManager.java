package com.dyad.orangehrm.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.dyad.orangehrm.config.ConfigReader;

/**
 * Owns the single Extent report for the run and the ExtentTest of the test running on each thread.
 * The report is written to reports/extent-report.html when flush() is called.
 */
public final class ExtentManager {

    public static final String REPORT_PATH = "reports/extent-report.html";

    private static final ExtentReports EXTENT = createReport();
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    private static ExtentReports createReport() {
        ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
        spark.config().setDocumentTitle("OrangeHRM Automation Report");
        spark.config().setReportName("HRMS Employee Lifecycle");

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Application", ConfigReader.get("base.url"));
        extent.setSystemInfo("Browser", ConfigReader.get("browser"));
        extent.setSystemInfo("Headless", ConfigReader.get("headless"));
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        return extent;
    }

    public static ExtentTest startTest(String name, String description) {
        ExtentTest test = EXTENT.createTest(name, description);
        CURRENT_TEST.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return CURRENT_TEST.get();
    }

    public static void endTest() {
        CURRENT_TEST.remove();
    }

    public static synchronized void flush() {
        EXTENT.flush();
    }
}
