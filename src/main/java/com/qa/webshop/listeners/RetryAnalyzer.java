package com.qa.webshop.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * RetryAnalyzer — attached to individual test methods via @Test(retryAnalyzer = RetryAnalyzer.class).
 *
 * Retries failed tests up to MAX_RETRY_COUNT times before marking them as definitively failed.
 *
 * This handles infrastructure-related flakiness (network blips, timing issues)
 * without masking real application bugs. Keep MAX_RETRY_COUNT low (1-2).
 *
 * Note: Retried tests show as "failed" in TestNG's default report but
 * the ExtentReportListener handles them correctly by only recording the final result.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);

    // Maximum number of retry attempts (not counting the first execution)
    private static final int MAX_RETRY_COUNT = 1;
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY_COUNT) {
            retryCount++;
            log.warn("Retrying test '{}' — attempt {} of {}",
                result.getMethod().getMethodName(), retryCount, MAX_RETRY_COUNT);
            return true;
        }
        log.error("Test '{}' failed after {} retry attempt(s). Marking as FAILED.",
            result.getMethod().getMethodName(), MAX_RETRY_COUNT);
        return false;
    }
}
