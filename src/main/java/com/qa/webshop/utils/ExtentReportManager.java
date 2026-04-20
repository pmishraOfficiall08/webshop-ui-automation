package com.qa.webshop.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.qa.webshop.config.ConfigLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Thread-safe ExtentReports singleton manager.
 *
 * Manages one ExtentReports instance shared across all tests,
 * with a ThreadLocal ExtentTest to isolate per-test reporting
 * during parallel execution.
 *
 * Lifecycle:
 *   ExtentReportListener calls:
 *     - initReports()    → once before suite
 *     - createTest()     → before each test method
 *     - flushReports()   → once after suite
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);

    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> testThreadLocal = new ThreadLocal<>();

    private ExtentReportManager() {}

    /**
     * Initializes the ExtentReports instance with Spark (HTML) reporter.
     * Call once at suite start.
     */
    public static synchronized void initReports() {
        if (extentReports != null) return; // Guard against double-init in parallel suites

        String reportPath = ConfigLoader.getInstance().getConfig()
            .getReporting().getExtentReportPath();

        try {
            Files.createDirectories(Paths.get(reportPath).getParent());
        } catch (Exception e) {
            log.warn("Could not create report directory: {}", e.getMessage());
        }

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setDocumentTitle("Webshop E2E Automation Report");
        spark.config().setReportName("QA Automation Test Results");
        spark.config().setTheme(Theme.DARK);
        spark.config().setEncoding("UTF-8");
        spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

        extentReports = new ExtentReports();
        extentReports.attachReporter(spark);

        // System info shown in the report dashboard
        extentReports.setSystemInfo("Environment",  System.getProperty("env", "test"));
        extentReports.setSystemInfo("Browser",      System.getProperty("browser", "chrome"));
        extentReports.setSystemInfo("OS",           System.getProperty("os.name"));
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        extentReports.setSystemInfo("Base URL",
            ConfigLoader.getInstance().getConfig().getApplication().getBaseUrl());

        log.info("ExtentReports initialized. Report will be saved at: {}", reportPath);
    }

    /**
     * Creates a new ExtentTest node for the current thread.
     * Called before each test method.
     */
    public static synchronized ExtentTest createTest(String testName, String description) {
        ExtentTest test = extentReports.createTest(testName, description);
        testThreadLocal.set(test);
        return test;
    }

    public static synchronized ExtentTest createTest(String testName) {
        return createTest(testName, "");
    }

    /**
     * Returns the ExtentTest for the current thread.
     * Never returns null — logs a warning if accessed before createTest().
     */
    public static ExtentTest getTest() {
        ExtentTest test = testThreadLocal.get();
        if (test == null) {
            log.warn("ExtentTest accessed before createTest() was called for thread: {}",
                Thread.currentThread().getName());
        }
        return test;
    }

    /**
     * Removes the current thread's test reference (cleanup after test).
     */
    public static void removeTest() {
        testThreadLocal.remove();
    }

    /**
     * Flushes and writes the HTML report to disk.
     * MUST be called at suite end — otherwise the report file is incomplete.
     */
    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("ExtentReports flushed. Report generation complete.");
        }
    }
}
