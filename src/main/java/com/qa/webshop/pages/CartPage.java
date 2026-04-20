package com.qa.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object for the Shopping Cart page.
 *
 * URL: /cart
 *
 * Handles:
 * - Verifying items in cart
 * - Updating quantities
 * - Proceeding to checkout
 * - Reading cart totals
 */
public class CartPage extends BasePage {

    // =========================================================
    //  Locators
    // =========================================================

    @FindBy(css = ".cart-item-row")
    private List<WebElement> cartItemRows;

    private static final By CART_ITEMS           = By.cssSelector(".cart-item-row");
    private static final By CART_PRODUCT_NAMES   = By.cssSelector(".cart-item-row .product a");
    private static final By CART_TOTAL           = By.cssSelector(".cart-total-right .product-price");
    private static final By ORDER_TOTAL          = By.cssSelector(".order-total .product-price");
    private static final By CHECKOUT_BUTTON      = By.cssSelector("#checkout");
    private static final By TERMS_CHECKBOX       = By.cssSelector("#termsofservice");
    private static final By EMPTY_CART_MSG       = By.cssSelector(".no-data");
    private static final By REMOVE_ITEM_BUTTON   = By.cssSelector(".remove-btn");
    private static final By UPDATE_CART_BUTTON   = By.cssSelector(".update-cart-button");
    private static final By QUANTITY_FIELD       = By.cssSelector(".qty-input");
    private static final By CART_WRAPPER         = By.cssSelector(".shopping-cart-page");
    private static final By ESTIMATE_SHIPPING    = By.cssSelector(".estimate-shipping");
    private static final By GIFT_WRAP_CHECKBOX   = By.cssSelector(".gift-wrapping");

    // =========================================================
    //  Page Actions
    // =========================================================

    /**
     * Proceeds to checkout.
     * Accepts terms of service if the checkbox is present (some site configs require it).
     *
     * @return CheckoutPage
     */
    public CheckoutPage proceedToCheckout() {
        log.info("Proceeding to checkout from cart.");
        acceptTermsIfRequired();
        click(CHECKOUT_BUTTON);
        wait.waitForUrlContains("checkout");
        log.info("Navigated to checkout page.");
        return new CheckoutPage();
    }

    /**
     * Accepts the "Terms of service" checkbox if it's displayed and unchecked.
     */
    private void acceptTermsIfRequired() {
        if (isDisplayed(TERMS_CHECKBOX) && !isSelected(TERMS_CHECKBOX)) {
            log.info("Accepting Terms of Service.");
            click(TERMS_CHECKBOX);
        }
    }

    /**
     * Updates the quantity of the first cart item.
     */
    public CartPage updateQuantity(int quantity) {
        log.info("Updating cart item quantity to: {}", quantity);
        clearAndType(QUANTITY_FIELD, String.valueOf(quantity));
        click(UPDATE_CART_BUTTON);
        wait.waitForPageLoad();
        return this;
    }

    /**
     * Removes the first item from cart.
     */
    public CartPage removeFirstItem() {
        log.info("Removing first item from cart.");
        click(REMOVE_ITEM_BUTTON);
        wait.waitForPageLoad();
        return this;
    }

    // =========================================================
    //  Verification Methods
    // =========================================================

    /**
     * Returns list of product names in the cart.
     */
    public List<String> getCartProductNames() {
        wait.waitForVisible(CART_WRAPPER);
        return findAll(CART_PRODUCT_NAMES)
            .stream()
            .map(WebElement::getText)
            .map(String::trim)
            .collect(Collectors.toList());
    }

    /**
     * Returns number of line items in the cart.
     */
    public int getCartItemCount() {
        if (isDisplayed(EMPTY_CART_MSG)) return 0;
        return driver.findElements(CART_ITEMS).size();
    }

    /**
     * Checks if the cart contains at least one item with the given product name.
     */
    public boolean containsProduct(String productName) {
        List<String> names = getCartProductNames();
        log.info("Cart contains products: {}", names);
        return names.stream().anyMatch(n -> n.equalsIgnoreCase(productName));
    }

    /**
     * Checks whether the cart is empty.
     */
    public boolean isCartEmpty() {
        wait.waitForVisible(CART_WRAPPER);
        return isDisplayed(EMPTY_CART_MSG);
    }

    /**
     * Returns the order total text (before taxes/shipping).
     */
    public String getOrderTotal() {
        return getText(ORDER_TOTAL);
    }

    public boolean isOnCartPage() {
        return getCurrentUrl().contains("/cart") && isDisplayed(CART_WRAPPER);
    }
}
