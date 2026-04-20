package com.qa.webshop.pages;

import com.qa.webshop.config.ConfigLoader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object for the Demo Webshop Homepage.
 *
 * Responsibilities:
 * - Navigation to the homepage
 * - Header-level actions: search, login link, cart icon
 * - Verifying the homepage has loaded
 */
public class HomePage extends BasePage {

    private final String baseUrl = ConfigLoader.getInstance().getConfig().getApplication().getBaseUrl();

    // =========================================================
    //  Locators
    //  Using robust locators: CSS selectors & accessible attributes
    //  XPath used only when CSS is insufficient (e.g., text-based matching)
    // =========================================================

    @FindBy(css = "#small-searchterms")
    private WebElement searchBox;

    @FindBy(css = ".search-box-button[type='submit']")
    private WebElement searchButton;

    @FindBy(css = ".header-links a[href='/login']")
    private WebElement loginLink;

    @FindBy(css = ".header-links a[href='/logout']")
    private WebElement logoutLink;

    @FindBy(css = ".header-links .account")
    private WebElement accountDisplayName;

    @FindBy(css = ".cart-qty")
    private WebElement cartQuantityBadge;

    @FindBy(css = ".header-links a[href='/wishlist']")
    private WebElement wishlistLink;

    // Used to verify homepage is actually loaded
    private static final By HOMEPAGE_LOGO = By.cssSelector("div.header-logo a");
    private static final By ACCOUNT_NAME  = By.cssSelector(".header-links .account");
    private static final By LOGOUT_LINK   = By.cssSelector(".header-links a[href='/logout']");
    private static final By CART_LABEL    = By.cssSelector(".cart-qty");

    // =========================================================
    //  Page Actions
    // =========================================================

    /**
     * Opens the homepage and waits until the logo is visible.
     */
    public HomePage open() {
        log.info("Navigating to homepage: {}", baseUrl);
        navigateTo(baseUrl);
        wait.waitForVisible(HOMEPAGE_LOGO);
        log.info("Homepage loaded successfully.");
        return this;
    }

    /**
     * Clicks the Login link in the header.
     * Returns a LoginPage to allow fluent method chaining.
     */
    public LoginPage clickLoginLink() {
        log.info("Clicking 'Log in' link in header.");
        click(By.cssSelector(".header-links a[href='/login']"));
        return new LoginPage();
    }

    /**
     * Searches for a product using the header search box.
     * Returns SearchResultsPage.
     */
    public SearchResultsPage searchFor(String keyword) {
        log.info("Searching for product: '{}'", keyword);
        type(By.cssSelector("#small-searchterms"), keyword);
        click(By.cssSelector(".search-box-button[type='submit']"));
        wait.waitForUrlContains("search");
        return new SearchResultsPage();
    }

    /**
     * Logs out by clicking the Logout link in the header.
     */
    public HomePage logout() {
        log.info("Logging out current user.");
        click(LOGOUT_LINK);
        wait.waitForUrlContains("/");
        wait.waitForVisible(By.cssSelector(".header-links a[href='/login']"));
        log.info("Logout successful.");
        return this;
    }

    // =========================================================
    //  Verification Methods
    // =========================================================

    /**
     * Returns the email/display name shown in the header after login.
     */
    public String getLoggedInUserName() {
        return getText(ACCOUNT_NAME);
    }

    /**
     * Checks if the user appears to be logged in by verifying the logout link is visible.
     */
    public boolean isUserLoggedIn() {
        return isDisplayed(LOGOUT_LINK);
    }

    /**
     * Returns the current cart item count from the header badge.
     * Format: "(N)" — stripped to the numeric value.
     */
    public int getCartItemCount() {
        String rawText = getText(CART_LABEL);
        // Badge text format: "(3)" — extract numeric value
        return Integer.parseInt(rawText.replaceAll("[^0-9]", ""));
    }

    /**
     * Navigates to the shopping cart via header icon.
     */
    public CartPage goToCart() {
        log.info("Navigating to cart from homepage header.");
        click(By.cssSelector(".cart-qty"));
        return new CartPage();
    }
}
