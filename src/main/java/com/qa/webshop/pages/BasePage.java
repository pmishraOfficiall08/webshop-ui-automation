package com.qa.webshop.pages;

import com.qa.webshop.core.DriverFactory;
import com.qa.webshop.core.WaitManager;
import com.qa.webshop.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * Base class for all Page Objects.
 *
 * Encapsulates common WebDriver interactions with:
 * - Robust waits before every action (eliminates flakiness)
 * - Meaningful logging for each interaction
 * - JS fallback for click when standard click is blocked
 * - Centralized exception wrapping with context-rich error messages
 *
 * All page classes extend BasePage — they do NOT directly use WebDriver APIs.
 */
public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final WebDriver driver;
    protected final WaitManager wait;
    protected final Actions actions;

    protected BasePage() {
        this.driver = DriverFactory.getDriver();
        this.wait = new WaitManager(driver);
        this.actions = new Actions(driver);
        // Initialize @FindBy annotated fields using PageFactory
        PageFactory.initElements(driver, this);
    }

    // =========================================================
    //  Navigation
    // =========================================================

    protected void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        driver.get(url);
        wait.waitForPageLoad();
    }

    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    protected String getPageTitle() {
        return driver.getTitle();
    }

    // =========================================================
    //  Click Actions
    // =========================================================

    /**
     * Waits for element to be clickable, then clicks.
     * Preferred over raw click — avoids ElementClickInterceptedException.
     */
    protected void click(By locator) {
        log.debug("Clicking element: {}", locator);
        try {
            wait.waitForClickable(locator).click();
        } catch (ElementClickInterceptedException e) {
            log.warn("Click intercepted for {}. Retrying with JS click.", locator);
            jsClick(locator);
        }
    }

    protected void click(WebElement element) {
        log.debug("Clicking element: {}", element);
        try {
            wait.waitForClickable(element).click();
        } catch (ElementClickInterceptedException e) {
            log.warn("Click intercepted. Retrying with JS click.");
            jsClick(element);
        }
    }

    /**
     * JavaScript click — bypasses overlays and sticky headers.
     * Use when standard click reliably fails on an element.
     */
    protected void jsClick(By locator) {
        log.debug("JS clicking element: {}", locator);
        WebElement element = wait.waitForPresence(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void hoverAndClick(By locator) {
        WebElement element = wait.waitForVisible(locator);
        actions.moveToElement(element).click().perform();
    }

    // =========================================================
    //  Input Actions
    // =========================================================

    /**
     * Clears field and types text.
     * Always clears first to prevent appending to existing values.
     */
    protected void type(By locator, String text) {
        log.debug("Typing '{}' into: {}", text, locator);
        WebElement element = wait.waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Clears via triple-click (handles fields where clear() doesn't work).
     */
    protected void clearAndType(By locator, String text) {
        log.debug("Clear-and-type '{}' into: {}", text, locator);
        WebElement element = wait.waitForClickable(locator);
        element.sendKeys(Keys.CONTROL + "a");
        element.sendKeys(Keys.DELETE);
        element.sendKeys(text);
    }

    protected void pressEnter(By locator) {
        wait.waitForVisible(locator).sendKeys(Keys.ENTER);
    }

    // =========================================================
    //  Select / Dropdown
    // =========================================================

    protected void selectByVisibleText(By locator, String text) {
        log.debug("Selecting '{}' from dropdown: {}", text, locator);
        new Select(wait.waitForVisible(locator)).selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        log.debug("Selecting value '{}' from dropdown: {}", value, locator);
        new Select(wait.waitForVisible(locator)).selectByValue(value);
    }

    protected String getSelectedOption(By locator) {
        return new Select(wait.waitForVisible(locator)).getFirstSelectedOption().getText();
    }

    // =========================================================
    //  Element Text / Attribute Retrieval
    // =========================================================

    protected String getText(By locator) {
        return wait.waitForVisible(locator).getText().trim();
    }

    protected String getText(WebElement element) {
        return wait.waitForVisible(element).getText().trim();
    }

    protected String getAttribute(By locator, String attribute) {
        return wait.waitForPresence(locator).getAttribute(attribute);
    }

    protected List<WebElement> findAll(By locator) {
        return wait.waitForAllVisible(locator);
    }

    // =========================================================
    //  Visibility / State Checks
    // =========================================================

    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected boolean isEnabled(By locator) {
        try {
            return driver.findElement(locator).isEnabled();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    protected boolean isSelected(By locator) {
        return wait.waitForPresence(locator).isSelected();
    }

    // =========================================================
    //  Scroll
    // =========================================================

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected void scrollToElement(By locator) {
        scrollToElement(wait.waitForPresence(locator));
    }

    protected void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    // =========================================================
    //  Alert Handling
    // =========================================================

    protected void acceptAlert() {
        wait.waitFor(org.openqa.selenium.support.ui.ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
    }

    // =========================================================
    //  Utility
    // =========================================================

    protected void captureScreenshot(String name) {
        ScreenshotUtil.capture(driver, name);
    }

    protected void waitForUrlToContain(String fragment) {
        wait.waitForUrlContains(fragment);
    }
}
