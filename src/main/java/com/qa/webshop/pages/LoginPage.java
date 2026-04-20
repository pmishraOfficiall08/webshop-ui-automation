package com.qa.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object for the Login page.
 *
 * URL: /login
 *
 * Handles:
 * - Standard credential-based login
 * - Login failure detection
 * - Post-login state verification
 */
public class LoginPage extends BasePage {

    // =========================================================
    //  Locators
    // =========================================================

    @FindBy(css = "#Email")
    private WebElement emailField;

    @FindBy(css = "#Password")
    private WebElement passwordField;

    @FindBy(css = "input.login-button[type='submit']")
    private WebElement loginButton;

    @FindBy(css = ".validation-summary-errors")
    private WebElement validationErrorSummary;

    @FindBy(css = ".field-validation-error[data-valmsg-for='Email']")
    private WebElement emailFieldError;

    @FindBy(css = ".field-validation-error[data-valmsg-for='Password']")
    private WebElement passwordFieldError;

    private static final By EMAIL_FIELD       = By.cssSelector("#Email");
    private static final By PASSWORD_FIELD    = By.cssSelector("#Password");
    private static final By LOGIN_BUTTON      = By.cssSelector("input.login-button[type='submit']");
    private static final By LOGIN_ERROR       = By.cssSelector(".validation-summary-errors");
    private static final By LOGOUT_LINK       = By.cssSelector(".header-links a[href='/logout']");
    private static final By REMEMBER_ME       = By.cssSelector("#RememberMe");

    // =========================================================
    //  Page Actions
    // =========================================================

    /**
     * Enters email, password, and submits the login form.
     *
     * @return HomePage on success (navigation occurs after login)
     */
    public HomePage login(String email, String password) {
        log.info("Attempting login with email: {}", email);
        enterEmail(email);
        enterPassword(password);
        submitLogin();
        // Verify login success by checking for logout link in header
        wait.waitForVisible(LOGOUT_LINK, 15);
        log.info("Login successful for user: {}", email);
        return new HomePage();
    }

    /**
     * Attempts login and expects it to fail.
     * Use this for negative test cases.
     *
     * @return LoginPage (stays on same page)
     */
    public LoginPage loginExpectingFailure(String email, String password) {
        log.info("Attempting login expecting failure for: {}", email);
        enterEmail(email);
        enterPassword(password);
        submitLogin();
        wait.waitForVisible(LOGIN_ERROR);
        log.warn("Login failed as expected for: {}", email);
        return this;
    }

    public LoginPage enterEmail(String email) {
        log.debug("Entering email: {}", email);
        type(EMAIL_FIELD, email);
        return this;
    }

    public LoginPage enterPassword(String password) {
        log.debug("Entering password.");
        type(PASSWORD_FIELD, password);
        return this;
    }

    public LoginPage checkRememberMe() {
        log.debug("Checking 'Remember me' checkbox.");
        if (!isSelected(REMEMBER_ME)) {
            click(REMEMBER_ME);
        }
        return this;
    }

    public void submitLogin() {
        log.debug("Submitting login form.");
        click(LOGIN_BUTTON);
    }

    // =========================================================
    //  Verification Methods
    // =========================================================

    /**
     * Returns the validation error message text when login fails.
     */
    public String getLoginErrorMessage() {
        return getText(LOGIN_ERROR);
    }

    /**
     * Checks whether a login validation error is currently displayed.
     */
    public boolean hasLoginError() {
        return isDisplayed(LOGIN_ERROR);
    }

    /**
     * Verifies the page is the login page by checking URL and presence of form.
     */
    public boolean isOnLoginPage() {
        return getCurrentUrl().contains("/login") && isDisplayed(EMAIL_FIELD);
    }
}
