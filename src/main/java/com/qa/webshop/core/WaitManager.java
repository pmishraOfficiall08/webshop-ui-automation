package com.qa.webshop.core;

import com.qa.webshop.config.ConfigLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

/**
 * Centralised explicit-wait manager.
 *
 * All waits use Selenium's WebDriverWait or FluentWait with configurable timeouts.
 * Implicit waits are deliberately NOT used — they interact poorly with explicit waits
 * and can cause unpredictable behavior.
 *
 * Usage: inject via BasePage or instantiate with the current thread's driver.
 */
public class WaitManager {

    private static final Logger log = LogManager.getLogger(WaitManager.class);

    private final WebDriver driver;
    private final int defaultTimeout;
    private final WebDriverWait defaultWait;

    public WaitManager(WebDriver driver) {
        this.driver = driver;
        this.defaultTimeout = ConfigLoader.getInstance().getConfig().getTimeouts().getExplicitWait();
        this.defaultWait = new WebDriverWait(driver, Duration.ofSeconds(defaultTimeout));
    }

    // =========================================================
    //  Visibility Waits
    // =========================================================

    /**
     * Waits for an element to be visible within the default timeout.
     */
    public WebElement waitForVisible(By locator) {
        log.debug("Waiting for element to be visible: {}", locator);
        return defaultWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForVisible(By locator, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
            .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForVisible(WebElement element) {
        return defaultWait.until(ExpectedConditions.visibilityOf(element));
    }

    public List<WebElement> waitForAllVisible(By locator) {
        log.debug("Waiting for all elements to be visible: {}", locator);
        return defaultWait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    // =========================================================
    //  Clickability Waits
    // =========================================================

    public WebElement waitForClickable(By locator) {
        log.debug("Waiting for element to be clickable: {}", locator);
        return defaultWait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForClickable(WebElement element) {
        return defaultWait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public WebElement waitForClickable(By locator, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
            .until(ExpectedConditions.elementToBeClickable(locator));
    }

    // =========================================================
    //  Presence Waits
    // =========================================================

    /**
     * Waits for element to exist in DOM (not necessarily visible).
     * Useful for hidden inputs or elements populated before display.
     */
    public WebElement waitForPresence(By locator) {
        log.debug("Waiting for element presence in DOM: {}", locator);
        return defaultWait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public List<WebElement> waitForAllPresent(By locator) {
        return defaultWait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    // =========================================================
    //  URL / Title / Text Waits
    // =========================================================

    public boolean waitForUrlContains(String urlFragment) {
        log.debug("Waiting for URL to contain: {}", urlFragment);
        return defaultWait.until(ExpectedConditions.urlContains(urlFragment));
    }

    public boolean waitForUrlContains(String urlFragment, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
            .until(ExpectedConditions.urlContains(urlFragment));
    }

    public boolean waitForTitleContains(String title) {
        return defaultWait.until(ExpectedConditions.titleContains(title));
    }

    public boolean waitForTextPresent(By locator, String text) {
        log.debug("Waiting for text '{}' in element: {}", text, locator);
        return defaultWait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public boolean waitForTextNotEmpty(By locator) {
        return defaultWait.until(driver -> {
            String text = driver.findElement(locator).getText();
            return text != null && !text.trim().isEmpty();
        });
    }

    // =========================================================
    //  Disappearance / Staleness Waits
    // =========================================================

    public boolean waitForInvisibility(By locator) {
        log.debug("Waiting for element to become invisible: {}", locator);
        return defaultWait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public boolean waitForInvisibility(WebElement element) {
        return defaultWait.until(ExpectedConditions.invisibilityOf(element));
    }

    public boolean waitForStaleness(WebElement element) {
        return defaultWait.until(ExpectedConditions.stalenessOf(element));
    }

    // =========================================================
    //  Element State Waits
    // =========================================================

    public boolean waitForAttributeContains(By locator, String attribute, String value) {
        return defaultWait.until(
            ExpectedConditions.attributeContains(locator, attribute, value)
        );
    }

    // =========================================================
    //  Fluent Wait (for polling with custom ignore exceptions)
    // =========================================================

    /**
     * Creates a FluentWait with polling interval — useful for elements that
     * appear intermittently (e.g., lazy-loaded content, animation transitions).
     */
    public <T> T fluentWait(Function<WebDriver, T> condition, int timeoutSeconds, int pollMillis) {
        return new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(timeoutSeconds))
            .pollingEvery(Duration.ofMillis(pollMillis))
            .ignoring(NoSuchElementException.class)
            .ignoring(StaleElementReferenceException.class)
            .until(condition);
    }

    /**
     * Waits for an element to appear with polling — retries every 500ms.
     * Useful for elements that load after AJAX calls.
     */
    public WebElement waitForVisibleWithPolling(By locator) {
        return fluentWait(
            d -> {
                WebElement el = d.findElement(locator);
                return el.isDisplayed() ? el : null;
            },
            defaultTimeout,
            500
        );
    }

    // =========================================================
    //  Custom Conditions
    // =========================================================

    public <T> T waitFor(ExpectedCondition<T> condition) {
        return defaultWait.until(condition);
    }

    public <T> T waitFor(ExpectedCondition<T> condition, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(condition);
    }

    /**
     * Checks if an element is present without throwing — returns false if missing.
     * Useful for conditional UI checks without wait overhead.
     */
    public boolean isElementPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Waits for page load complete via JavaScript ready state.
     * Use after navigation to ensure the page DOM is fully loaded.
     */
    public void waitForPageLoad() {
        log.debug("Waiting for page document.readyState == complete");
        defaultWait.until(d -> ((JavascriptExecutor) d)
            .executeScript("return document.readyState").equals("complete"));
    }
}
