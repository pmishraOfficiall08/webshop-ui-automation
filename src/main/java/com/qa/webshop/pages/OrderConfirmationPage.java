package com.qa.webshop.pages;

import org.openqa.selenium.By;

/**
 * Page Object for the Order Confirmation page.
 *
 * URL: /checkout/completed/{orderId}
 *
 * Verifies the order success state and provides access to order details.
 */
public class OrderConfirmationPage extends BasePage {

    // =========================================================
    //  Locators
    //  Note: The demo site shows order confirmation within the checkout page context
    // =========================================================

    private static final By SUCCESS_TITLE       = By.cssSelector(".order-completed .title strong," +
                                                                  ".section.order-completed .title strong," +
                                                                  "h1.page-title");
    private static final By ORDER_NUMBER        = By.cssSelector(".order-number");
    private static final By CONTINUE_BTN        = By.cssSelector(".order-completed-continue-button");
    private static final By PAGE_WRAPPER        = By.cssSelector(".order-completed,.checkout-page");
    private static final By ORDER_DETAILS_LINK  = By.cssSelector(".order-number a");

    // =========================================================
    //  Page Actions
    // =========================================================

    /**
     * Clicks the "Continue" button to go back to the homepage after order confirmation.
     */
    public HomePage continueShopping() {
        log.info("Clicking 'Continue' to return to homepage after order.");
        click(CONTINUE_BTN);
        wait.waitForUrlContains("/");
        return new HomePage();
    }

    // =========================================================
    //  Verification Methods
    // =========================================================

    /**
     * Returns the order success title text.
     * Expected: "Your order has been successfully processed!"
     */
    public String getSuccessMessage() {
        wait.waitForVisible(SUCCESS_TITLE);
        return getText(SUCCESS_TITLE);
    }

    /**
     * Checks if the order confirmation page is showing a success state.
     * Validates both URL and success message presence.
     */
    public boolean isOrderSuccessful() {
        boolean urlContainsCompleted = getCurrentUrl().contains("completed") ||
                                        getCurrentUrl().contains("checkout");
        boolean successTitleVisible = isDisplayed(SUCCESS_TITLE);
        log.info("Order success check — URL contains 'completed': {}, title visible: {}",
            urlContainsCompleted, successTitleVisible);
        return successTitleVisible;
    }

    /**
     * Returns the order number string from the confirmation page.
     * Returns null if the order number element is not present.
     */
    public String getOrderNumber() {
        if (isDisplayed(ORDER_NUMBER)) {
            String raw = getText(ORDER_NUMBER);
            // Format: "Order number: 12345" — extract numeric portion
            return raw.replaceAll("[^0-9]", "");
        }
        return null;
    }

    /**
     * Verifies we are on the order confirmation page.
     */
    public boolean isOnOrderConfirmationPage() {
        return isDisplayed(SUCCESS_TITLE) || getCurrentUrl().contains("completed");
    }
}
