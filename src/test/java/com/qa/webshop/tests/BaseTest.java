package com.qa.webshop.tests;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.qa.webshop.config.AppConfig;
import com.qa.webshop.config.ConfigLoader;
import com.qa.webshop.core.DriverFactory;
import com.qa.webshop.listeners.ExtentReportListener;
import com.qa.webshop.listeners.RetryListener;
import com.qa.webshop.utils.ExtentReportManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

/**
 * Abstract base class for all test classes.
 *
 * Responsibilities:
 * - Initialize and tear down WebDriver per test method (thread-safe for parallel execution)
 * - Provide convenient access to config and driver
 * - Add structured log markers for test boundaries
 * - Integrate with ExtentReport via step logging helpers
 *
 * All test classes MUST extend BaseTest.
 *
 * Thread safety:
 * - DriverFactory uses ThreadLocal — each parallel thread has its own isolated driver
 * - ExtentReportManager uses ThreadLocal — each thread has its own test node
 */
@Listeners({ExtentReportListener.class, RetryListener.class})
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected AppConfig config = ConfigLoader.getInstance().getConfig();

    // =========================================================
    //  TestNG Lifecycle Hooks
    // =========================================================

    /**
     * Runs before each test method.
     * Initialises a fresh WebDriver for the current thread.
     *
     * @param browserParam  Optional browser override from TestNG parameter tag
     *                      (e.g., <parameter name="browser" value="firefox"/>)
     */
    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@Optional String browserParam) {
        String browser = (browserParam != null && !browserParam.isBlank())
            ? browserParam
            : System.getProperty("browser", config.getBrowser().getDefault() != null
                ? config.getBrowser().getDefault() : "chrome");

        log.info("========================================");
        log.info("Setting up test — Browser: [{}] | Thread: [{}]",
            browser, Thread.currentThread().getName());
        log.info("========================================");

        DriverFactory.initDriver(browser.toLowerCase());
    }

    /**
     * Runs after each test method, regardless of pass/fail.
     * Ensures driver is always quit — prevents resource leaks in parallel runs.
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        log.info("Tearing down test: [{}] | Status: [{}]",
            result.getMethod().getMethodName(),
            mapStatus(result.getStatus()));
        DriverFactory.quitDriver();
    }

    // =========================================================
    //  Protected Accessors for Subclasses
    // =========================================================

    /**
     * Returns the WebDriver for the current thread.
     * Never store this reference — always use getDriver() inline to ensure thread safety.
     */
    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    /**
     * Returns the base application URL from config.
     */
    protected String getBaseUrl() {
        return config.getApplication().getBaseUrl();
    }

    // =========================================================
    //  ExtentReport Step Helpers
    //  Subclasses use these to add structured steps to the HTML report
    // =========================================================

    protected void logStep(String message) {
        log.info("[STEP] {}", message);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) test.log(Status.INFO, message);
    }

    protected void logPass(String message) {
        log.info("[PASS] {}", message);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) test.log(Status.PASS, message);
    }

    protected void logFail(String message) {
        log.error("[FAIL] {}", message);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) test.log(Status.FAIL, message);
    }

    protected void logWarning(String message) {
        log.warn("[WARN] {}", message);
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) test.log(Status.WARNING, message);
    }

    // =========================================================
    //  Internal Helpers
    // =========================================================

    private String mapStatus(int testNgStatus) {
        return switch (testNgStatus) {
            case ITestResult.SUCCESS -> "PASSED";
            case ITestResult.FAILURE -> "FAILED";
            case ITestResult.SKIP    -> "SKIPPED";
            default                  -> "UNKNOWN";
        };
    }
}
