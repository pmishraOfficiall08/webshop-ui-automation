package com.qa.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * Page Object for the Product Detail Page (PDP).
 *
 * URL: /productname (e.g., /build-your-own-computer)
 *
 * Handles:
 * - Reading product name and price
 * - Configuring product options (processor, RAM, HDD, etc.)
 * - Adding product to cart
 * - Handling the cart notification bar
 */
public class ProductPage extends BasePage {

    // =========================================================
    //  Locators
    // =========================================================

    @FindBy(css = ".product-name h1")
    private WebElement productName;

    @FindBy(css = ".product-price span")
    private WebElement productPrice;

    @FindBy(css = "#add-to-cart-button-")
    private WebElement addToCartButton;

    private static final By PRODUCT_NAME          = By.cssSelector(".product-name h1");
    private static final By PRODUCT_PRICE         = By.cssSelector(".product-price span");
    private static final By ADD_TO_CART_BUTTON    = By.cssSelector("[id^='add-to-cart-button-']");
    private static final By SUCCESS_NOTIFICATION  = By.cssSelector("#bar-notification .content");
    private static final By NOTIFICATION_CLOSE    = By.cssSelector("#bar-notification .close");
    private static final By NOTIFICATION_BAR      = By.cssSelector("#bar-notification");
    private static final By QUANTITY_INPUT        = By.cssSelector("[id^='addtocart_'][id$='_EnteredQuantity']");

    // Product configuration selectors (specific to "Build your own computer")
    private static final By PROCESSOR_DROPDOWN    = By.cssSelector("[id*='product_attribute'][title='Processor']," +
                                                                    "select[data-attribute-name*='processor' i]");
    private static final By RAM_DROPDOWN          = By.cssSelector("select[data-attribute-name*='RAM' i]," +
                                                                    "select[data-attribute-name*='memory' i]");
    private static final By HDD_OPTIONS           = By.cssSelector("input[type='radio'][id*='hdd' i]," +
                                                                    "input[type='radio'][data-attribute*='HDD' i]");
    private static final By OS_OPTIONS            = By.cssSelector("input[type='radio'][id*='os' i]," +
                                                                    "input[type='radio'][data-attribute*='OS' i]");
    private static final By SOFTWARE_CHECKBOXES   = By.cssSelector("input[type='checkbox'][id*='software' i]," +
                                                                    "input[type='checkbox'][data-attribute*='software' i]");

    // Generic attribute locators — matches any select, radio, or checkbox attribute on the page
    private static final By ALL_SELECT_ATTRIBUTES = By.cssSelector(".attributes select");
    private static final By ALL_RADIO_ATTRIBUTES  = By.cssSelector(".attributes input[type='radio']");

    // =========================================================
    //  Product Information
    // =========================================================

    public String getProductName() {
        return getText(PRODUCT_NAME);
    }

    public String getProductPrice() {
        return getText(PRODUCT_PRICE);
    }

    // =========================================================
    //  Product Configuration
    // =========================================================

    /**
     * Selects the first available option for all required dropdowns.
     * Handles "Build your own computer"-style configurable products.
     *
     * For real tests, use specific configuration methods below.
     */
    public ProductPage selectDefaultOptions() {
        log.info("Selecting default options for configurable product.");
        List<WebElement> selects = driver.findElements(ALL_SELECT_ATTRIBUTES);
        for (WebElement select : selects) {
            try {
                selectByIndex(select, 1); // Skip "-- Please select --" at index 0
            } catch (Exception e) {
                log.warn("Could not auto-select dropdown option: {}", e.getMessage());
            }
        }
        // Select first radio button in each group
        List<WebElement> radios = driver.findElements(ALL_RADIO_ATTRIBUTES);
        if (!radios.isEmpty()) {
            // Group by name attribute and select first of each group
            radios.stream()
                .collect(java.util.stream.Collectors.groupingBy(r -> r.getAttribute("name")))
                .values()
                .forEach(group -> {
                    if (!group.isEmpty() && !group.get(0).isSelected()) {
                        group.get(0).click();
                    }
                });
        }
        return this;
    }

    public ProductPage selectProcessor(String processorText) {
        log.info("Selecting processor: {}", processorText);
        selectByVisibleText(ALL_SELECT_ATTRIBUTES, processorText);
        return this;
    }

    public ProductPage selectRam(String ramText) {
        log.info("Selecting RAM: {}", ramText);
        // RAM is typically the second select on the page
        List<WebElement> selects = driver.findElements(ALL_SELECT_ATTRIBUTES);
        if (selects.size() > 1) {
            new org.openqa.selenium.support.ui.Select(selects.get(1)).selectByVisibleText(ramText);
        }
        return this;
    }

    public ProductPage setQuantity(int quantity) {
        log.info("Setting quantity to: {}", quantity);
        clearAndType(QUANTITY_INPUT, String.valueOf(quantity));
        return this;
    }

    // =========================================================
    //  Add to Cart
    // =========================================================

    /**
     * Clicks "Add to cart" and waits for the success notification.
     * Handles products requiring configuration (selects first option automatically).
     *
     * @return this page (notification confirms add without navigating away)
     */
    public ProductPage addToCart() {
        log.info("Adding product to cart: '{}'", getProductName());
        click(ADD_TO_CART_BUTTON);
        // Wait for notification bar to appear with success message
        wait.waitForVisible(SUCCESS_NOTIFICATION);
        String notificationText = getText(SUCCESS_NOTIFICATION);
        log.info("Cart notification received: '{}'", notificationText);

        if (!notificationText.toLowerCase().contains("added")) {
            log.warn("Unexpected cart notification: {}", notificationText);
        }
        return this;
    }

    /**
     * Adds product to cart and navigates to cart page via the notification link.
     */
    public CartPage addToCartAndGoToCart() {
        addToCart();
        // Click the "shopping cart" link within the notification bar
        By cartLinkInNotification = By.cssSelector("#bar-notification a[href='/cart']");
        click(cartLinkInNotification);
        wait.waitForUrlContains("/cart");
        return new CartPage();
    }

    /**
     * Dismisses the cart success notification.
     */
    public ProductPage dismissNotification() {
        if (isDisplayed(NOTIFICATION_BAR)) {
            click(NOTIFICATION_CLOSE);
            wait.waitForInvisibility(NOTIFICATION_BAR);
        }
        return this;
    }

    // =========================================================
    //  Verification
    // =========================================================

    public boolean isAddToCartSuccessful() {
        String text = getText(SUCCESS_NOTIFICATION);
        return text != null && (text.contains("added") || text.contains("cart"));
    }

    public String getCartNotificationText() {
        return getText(SUCCESS_NOTIFICATION);
    }

    // =========================================================
    //  Internal Helpers
    // =========================================================

    private void selectByIndex(WebElement selectElement, int index) {
        new org.openqa.selenium.support.ui.Select(selectElement).selectByIndex(index);
    }
}
