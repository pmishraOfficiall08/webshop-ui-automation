package com.qa.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object for the Search Results page.
 *
 * URL: /search?q={keyword}
 *
 * Handles:
 * - Verifying search results are displayed
 * - Selecting a product from the results
 * - Adding a product directly to cart from the listing
 */
public class SearchResultsPage extends BasePage {

    // =========================================================
    //  Locators
    // =========================================================

    private static final By SEARCH_RESULTS_WRAPPER = By.cssSelector(".search-results");
    private static final By PRODUCT_ITEMS          = By.cssSelector(".product-item");
    private static final By PRODUCT_TITLES         = By.cssSelector(".product-item .product-title a");
    private static final By NO_RESULTS_MSG         = By.cssSelector(".no-result");
    private static final By SEARCH_IN_PROGRESS     = By.cssSelector(".ajax-loading-block-window");

    // =========================================================
    //  Page Actions
    // =========================================================

    /**
     * Waits for search results to load and returns list of product names found.
     */
    public List<String> getProductNames() {
        wait.waitForVisible(SEARCH_RESULTS_WRAPPER);
        return findAll(PRODUCT_TITLES)
            .stream()
            .map(WebElement::getText)
            .collect(Collectors.toList());
    }

    /**
     * Clicks on a product by its exact title.
     * Navigates to the Product Details Page.
     */
    public ProductPage selectProductByName(String productName) {
        log.info("Selecting product from search results: '{}'", productName);
        wait.waitForVisible(SEARCH_RESULTS_WRAPPER);

        // Dynamic XPath matching product title text
        By productLink = By.xpath(
            String.format("//h2[@class='product-title']/a[normalize-space(text())='%s']", productName)
        );

        click(productLink);
        return new ProductPage();
    }

    /**
     * Selects the first product in the search results.
     * Useful when exact product name is not critical.
     */
    public ProductPage selectFirstProduct() {
        log.info("Selecting first product from search results.");
        wait.waitForVisible(PRODUCT_ITEMS);
        List<WebElement> products = findAll(PRODUCT_ITEMS);
        if (products.isEmpty()) {
            throw new IllegalStateException("No products found in search results.");
        }
        String firstProductName = products.get(0).findElement(By.cssSelector(".product-title a")).getText();
        log.info("First product found: '{}'", firstProductName);
        click(By.cssSelector(".product-item:first-child .product-title a"));
        return new ProductPage();
    }

    /**
     * Adds the first search result to the cart directly (without visiting the product page).
     * Uses the "Add to cart" button on the listing — only available for simple products.
     */
    public CartPage addFirstProductToCartFromListing() {
        log.info("Adding first product to cart from search listing.");
        wait.waitForVisible(PRODUCT_ITEMS);
        click(By.cssSelector(".product-item:first-child .add-to-cart-button"));
        // Wait for the cart notification to appear and dismiss
        wait.waitForVisible(By.cssSelector("#bar-notification"));
        return new CartPage();
    }

    // =========================================================
    //  Verification Methods
    // =========================================================

    /**
     * Returns the total count of products shown in results.
     */
    public int getResultCount() {
        wait.waitForVisible(SEARCH_RESULTS_WRAPPER);
        return findAll(PRODUCT_ITEMS).size();
    }

    /**
     * Checks whether any results were returned.
     */
    public boolean hasResults() {
        return !isDisplayed(NO_RESULTS_MSG) && isDisplayed(PRODUCT_ITEMS);
    }

    /**
     * Returns the "no results" message if displayed.
     */
    public String getNoResultsMessage() {
        return getText(NO_RESULTS_MSG);
    }

    public boolean isOnSearchResultsPage() {
        return getCurrentUrl().contains("search") && isDisplayed(SEARCH_RESULTS_WRAPPER);
    }
}
