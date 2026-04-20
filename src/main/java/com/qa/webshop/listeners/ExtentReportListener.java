package com.qa.webshop.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.qa.webshop.core.DriverFactory;
import com.qa.webshop.utils.ExtentReportManager;
import com.qa.webshop.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG listener that hooks into the test lifecycle to:
 *
 * 1. Initialize the ExtentReport once before the suite
 * 2. Create a test node per test method (thread-safe for parallel execution)
 * 3. Log PASS / FAIL / SKIP status with metadata
 * 4. Capture and embed screenshots on test failure
 * 5. Flush the report after all tests complete
 *
 * Registered in testng-suite XML or via Maven Surefire plugin config.
 */
public class ExtentReportListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(ExtentReportListener.class);

    // =========================================================
    //  Suite-Level Lifecycle
    // =========================================================

    @Override
    public void onStart(ITestContext context) {
        log.info("===== Test Suite Starting: '{}' =====", context.getName());
        ExtentReportManager.initReports();
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("===== Test Suite Finished: '{}' — Passed: {}, Failed: {}, Skipped: {} =====",
            context.getName(),
            context.getPassedTests().size(),
            context.getFailedTests().size(),
            context.getSkippedTests().size()
        );
        ExtentReportManager.flushReports();
    }

    // =========================================================
    //  Test-Level Lifecycle
    // =========================================================

    @Override
    public void onTestStart(ITestResult result) {
        String testName   = result.getMethod().getMethodName();
        String className  = result.getTestClass().getName();
        String description = result.getMethod().getDescription();

        log.info("---> TEST STARTED: {} :: {}", className, testName);

        ExtentTest test = ExtentReportManager.createTest(
            testName,
            description.isBlank() ? "No description provided." : description
        );

        // Tag with test groups (e.g., @Test(groups = {"smoke", "regression"}))
        for (String group : result.getMethod().getGroups()) {
            test.assignCategory(group);
        }

        // Tag with class name as author/module
        test.assignAuthor(className.substring(className.lastIndexOf('.') + 1));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("<--- TEST PASSED: {}", result.getMethod().getMethodName());
        ExtentReportManager.getTest()
            .log(Status.PASS, "Test PASSED: " + result.getMethod().getMethodName());
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable cause = result.getThrowable();

        log.error("<--- TEST FAILED: {} | Reason: {}", testName,
            cause != null ? cause.getMessage() : "Unknown");

        ExtentTest test = ExtentReportManager.getTest();
        if (test == null) return;

        // Log the full stack trace in the report
        test.log(Status.FAIL, "Test FAILED: " + testName);
        if (cause != null) {
            test.log(Status.FAIL, cause);
        }

        // Embed screenshot in the report if driver is available
        embedScreenshotOnFailure(test, testName);

        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("---> TEST SKIPPED: {}", result.getMethod().getMethodName());
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.SKIP, "Test SKIPPED: " + result.getMethod().getMethodName());
            if (result.getThrowable() != null) {
                test.log(Status.SKIP, result.getThrowable());
            }
            ExtentReportManager.removeTest();
        }
    }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
        log.error("<--- TEST TIMED OUT: {}", result.getMethod().getMethodName());
        onTestFailure(result); // Treat timeouts as failures for reporting
    }

    // =========================================================
    //  Internal Helpers
    // =========================================================

    /**
     * Captures a screenshot and embeds it as Base64 in the Extent report.
     * Gracefully skips if the driver is unavailable (e.g., driver init failure).
     */
    private void embedScreenshotOnFailure(ExtentTest test, String testName) {
        try {
            WebDriver driver = DriverFactory.getDriver();
            String base64Screenshot = ScreenshotUtil.captureAsBase64(driver);

            if (base64Screenshot != null) {
                test.addScreenCaptureFromBase64String(base64Screenshot,
                    "Failure Screenshot: " + testName);
                log.info("Screenshot embedded in report for failed test: {}", testName);

                // Also save to disk for CI artifact archiving
                ScreenshotUtil.capture(driver, "FAILED_" + testName);
            }
        } catch (Exception e) {
            log.warn("Could not capture screenshot for failed test '{}': {}", testName, e.getMessage());
        }
    }
}
