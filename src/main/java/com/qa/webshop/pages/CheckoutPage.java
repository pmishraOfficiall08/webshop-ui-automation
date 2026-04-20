package com.qa.webshop.pages;

import com.qa.webshop.models.CheckoutDetails;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object for the Checkout page.
 *
 * URL: /checkout
 *
 * The Tricentis demo webshop uses a one-page checkout (OPC) with AJAX-driven steps.
 * Each step is a collapsible section that loads dynamically after the previous is completed.
 *
 * Flow:
 *   Billing Address → Shipping Address → Shipping Method → Payment Method → Payment Info → Confirm
 */
public class CheckoutPage extends BasePage {

    // =========================================================
    //  Billing Address Locators
    // =========================================================

    private static final By BILLING_FIRSTNAME     = By.cssSelector("#BillingNewAddress_FirstName");
    private static final By BILLING_LASTNAME      = By.cssSelector("#BillingNewAddress_LastName");
    private static final By BILLING_EMAIL         = By.cssSelector("#BillingNewAddress_Email");
    private static final By BILLING_COMPANY       = By.cssSelector("#BillingNewAddress_Company");
    private static final By BILLING_COUNTRY       = By.cssSelector("#BillingNewAddress_CountryId");
    private static final By BILLING_STATE         = By.cssSelector("#BillingNewAddress_StateProvinceId");
    private static final By BILLING_CITY          = By.cssSelector("#BillingNewAddress_City");
    private static final By BILLING_ADDRESS1      = By.cssSelector("#BillingNewAddress_Address1");
    private static final By BILLING_ZIP           = By.cssSelector("#BillingNewAddress_ZipPostalCode");
    private static final By BILLING_PHONE         = By.cssSelector("#BillingNewAddress_PhoneNumber");
    private static final By BILLING_CONTINUE_BTN  = By.cssSelector("#billing-buttons-container .new-address-next-step-button");

    // If user is logged in and has a saved address, the "ship to same address" checkbox appears
    private static final By SHIP_TO_SAME_CHECKBOX = By.cssSelector("#ShipToSameAddress");

    // =========================================================
    //  Shipping Address Locators
    // =========================================================

    private static final By SHIPPING_CONTINUE_BTN = By.cssSelector("#shipping-buttons-container .new-address-next-step-button");

    // =========================================================
    //  Shipping Method Locators
    // =========================================================

    private static final By SHIPPING_METHOD_RADIOS   = By.cssSelector("#shipping-method-buttons-container input[type='radio']," +
                                                                        ".shipping-method input[type='radio']");
    private static final By SHIPPING_METHOD_CONTINUE = By.cssSelector("#shipping-method-buttons-container .button-1");

    // =========================================================
    //  Payment Method Locators
    // =========================================================

    private static final By PAYMENT_METHOD_COD        = By.cssSelector("input[value*='Payments.CashOnDelivery']," +
                                                                        "input[id*='paymentmethod']");
    private static final By PAYMENT_METHOD_CONTINUE   = By.cssSelector("#payment-method-buttons-container .button-1");
    private static final By PAYMENT_INFO_CONTINUE     = By.cssSelector("#payment-info-buttons-container .button-1");

    // =========================================================
    //  Order Confirmation Locators
    // =========================================================

    private static final By CONFIRM_ORDER_BTN         = By.cssSelector("#confirm-order-buttons-container .button-1");
    private static final By ORDER_SUCCESS_TITLE        = By.cssSelector(".order-completed .title strong," +
                                                                         ".section.order-completed .title");
    private static final By ORDER_NUMBER              = By.cssSelector(".order-number strong");
    private static final By CHECKOUT_PAGE_WRAPPER     = By.cssSelector(".checkout-page");

    // Billing address dropdown (for saved addresses)
    private static final By BILLING_ADDRESS_DROPDOWN  = By.cssSelector("#billing-address-select");

    // =========================================================
    //  Public Checkout Flow Methods
    // =========================================================

    /**
     * Executes the complete checkout flow using the provided details.
     *
     * @param details CheckoutDetails model with billing/shipping info
     * @return OrderConfirmationPage
     */
    public OrderConfirmationPage completeCheckout(CheckoutDetails details) {
        log.info("Starting checkout process.");
        fillBillingAddress(details);
        continueFromBilling();
        continueFromShipping();
        selectShippingMethod();
        selectPaymentMethod();
        continueFromPaymentInfo();
        confirmOrder();
        return new OrderConfirmationPage();
    }

    /**
     * Fills in the billing address form.
     * Handles both the "new address" form and the saved-address dropdown.
     */
    public CheckoutPage fillBillingAddress(CheckoutDetails details) {
        log.info("Filling billing address for: {} {}", details.getFirstName(), details.getLastName());

        // If saved address dropdown is shown, select "New Address" if needed
        if (isDisplayed(BILLING_ADDRESS_DROPDOWN)) {
            log.info("Saved address dropdown found. Selecting new address entry.");
            selectByVisibleText(BILLING_ADDRESS_DROPDOWN, "New Address");
        }

        // Wait for the new address form to be visible
        wait.waitForVisible(BILLING_FIRSTNAME);

        type(BILLING_FIRSTNAME, details.getFirstName());
        type(BILLING_LASTNAME, details.getLastName());
        type(BILLING_EMAIL, details.getEmail());

        if (details.getCompany() != null && !details.getCompany().isBlank()) {
            type(BILLING_COMPANY, details.getCompany());
        }

        // Country selection triggers an AJAX update to populate states
        selectByVisibleText(BILLING_COUNTRY, details.getCountry());
        // Wait for state dropdown to update after country AJAX call
        wait.fluentWait(
            d -> {
                try {
                    WebElement stateSelect = d.findElement(BILLING_STATE);
                    return stateSelect.isEnabled() ? stateSelect : null;
                } catch (Exception e) { return null; }
            }, 10, 500
        );

        if (details.getState() != null && !details.getState().isBlank()) {
            try {
                selectByVisibleText(BILLING_STATE, details.getState());
            } catch (Exception e) {
                log.warn("Could not select state '{}'. May not be applicable for selected country.", details.getState());
            }
        }

        type(BILLING_CITY, details.getCity());
        type(BILLING_ADDRESS1, details.getAddress());
        type(BILLING_ZIP, details.getZip());
        type(BILLING_PHONE, details.getPhone());

        return this;
    }

    public CheckoutPage continueFromBilling() {
        log.info("Continuing from billing step.");
        click(BILLING_CONTINUE_BTN);
        // Wait for shipping section to load
        wait.waitForClickable(SHIPPING_CONTINUE_BTN, 15);
        return this;
    }

    public CheckoutPage continueFromShipping() {
        log.info("Continuing from shipping address step.");
        click(SHIPPING_CONTINUE_BTN);
        wait.waitForVisible(SHIPPING_METHOD_CONTINUE, 15);
        return this;
    }

    /**
     * Selects the first available shipping method.
     */
    public CheckoutPage selectShippingMethod() {
        log.info("Selecting shipping method.");
        wait.waitForVisible(SHIPPING_METHOD_RADIOS);
        // Select first available shipping option
        if (!isSelected(SHIPPING_METHOD_RADIOS)) {
            click(SHIPPING_METHOD_RADIOS);
        }
        click(SHIPPING_METHOD_CONTINUE);
        wait.waitForVisible(PAYMENT_METHOD_CONTINUE, 15);
        return this;
    }

    /**
     * Selects the first available payment method (Cash on Delivery or similar).
     */
    public CheckoutPage selectPaymentMethod() {
        log.info("Selecting payment method.");
        wait.waitForVisible(PAYMENT_METHOD_COD);
        // Select first payment option if not already selected
        if (!isSelected(PAYMENT_METHOD_COD)) {
            click(PAYMENT_METHOD_COD);
        }
        click(PAYMENT_METHOD_CONTINUE);
        wait.waitForVisible(PAYMENT_INFO_CONTINUE, 15);
        return this;
    }

    public CheckoutPage continueFromPaymentInfo() {
        log.info("Continuing from payment info step.");
        click(PAYMENT_INFO_CONTINUE);
        wait.waitForVisible(CONFIRM_ORDER_BTN, 15);
        return this;
    }

    /**
     * Clicks "Confirm Order" and waits for the success/confirmation page.
     */
    public OrderConfirmationPage confirmOrder() {
        log.info("Confirming order.");
        click(CONFIRM_ORDER_BTN);
        // Wait for order success message to appear
        wait.waitForVisible(ORDER_SUCCESS_TITLE, 20);
        log.info("Order confirmed successfully.");
        return new OrderConfirmationPage();
    }

    // =========================================================
    //  Verification
    // =========================================================

    public boolean isOnCheckoutPage() {
        return getCurrentUrl().contains("checkout") && isDisplayed(CHECKOUT_PAGE_WRAPPER);
    }
}
