package com.qa.webshop.tests;

import com.qa.webshop.models.CheckoutDetails;
import com.qa.webshop.pages.*;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * End-to-End Purchase Flow Test.
 *
 * Automates the full happy path:
 *   Login → Search → Select Product → Add to Cart →
 *   Verify Cart → Checkout → Fill Details → Confirm Order →
 *   Verify Success → Logout
 *
 * Also covers:
 * - Cart verification (product listed, count > 0)
 * - Order confirmation (success message present)
 * - Data-driven checkout (multiple billing detail sets)
 */
public class E2EPurchaseFlowTest extends BaseTest {

    // =========================================================
    //  Full E2E Happy Path
    // =========================================================

    @Test(
        groups = {"smoke", "regression", "e2e"},
        description = "Full purchase flow: login → search → add to cart → checkout → verify order success → logout."
    )
    public void testCompletePurchaseFlow() {

        // ── Step 1: Navigate to homepage ───────────────────────
        logStep("Step 1: Open homepage.");
        HomePage homePage = new HomePage().open();

        // ── Step 2: Login ──────────────────────────────────────
        logStep("Step 2: Navigate to login and authenticate.");
        String email    = config.getCredentials().getEmail();
        String password = config.getCredentials().getPassword();

        homePage = homePage.clickLoginLink().login(email, password);

        Assert.assertTrue(homePage.isUserLoggedIn(),
            "[ASSERTION] User should be logged in after providing valid credentials.");
        logPass("Login successful. User authenticated: " + homePage.getLoggedInUserName());

        // ── Step 3: Search for product ─────────────────────────
        logStep("Step 3: Search for product keyword: '" + config.getProduct().getSearchKeyword() + "'.");
        SearchResultsPage searchResults = homePage.searchFor(config.getProduct().getSearchKeyword());

        Assert.assertTrue(searchResults.hasResults(),
            "[ASSERTION] Search should return at least one result for keyword: '"
            + config.getProduct().getSearchKeyword() + "'.");
        logPass("Search returned " + searchResults.getResultCount() + " result(s).");

        // ── Step 4: Select product & add to cart ───────────────
        logStep("Step 4: Navigate to product page.");
        String expectedProduct = config.getProduct().getExpectedProductName();
        ProductPage productPage = searchResults.selectProductByName(expectedProduct);

        String actualProductName = productPage.getProductName();
        Assert.assertEquals(actualProductName, expectedProduct,
            "[ASSERTION] Product page title should match the selected product.");
        logPass("Navigated to product page: '" + actualProductName + "'.");

        logStep("Step 4b: Select default configuration options and add product to cart.");
        productPage.selectDefaultOptions().addToCart();

        Assert.assertTrue(productPage.isAddToCartSuccessful(),
            "[ASSERTION] Cart success notification should appear after adding product.");
        logPass("Product added to cart. Notification: " + productPage.getCartNotificationText());

        // ── Step 5: Navigate to cart and verify ───────────────
        logStep("Step 5: Navigate to cart and verify product is listed.");
        CartPage cartPage = homePage.goToCart();

        Assert.assertFalse(cartPage.isCartEmpty(),
            "[ASSERTION] Cart should not be empty after adding a product.");

        Assert.assertTrue(cartPage.containsProduct(expectedProduct),
            "[ASSERTION] Cart should contain the product: '" + expectedProduct + "'. " +
            "Actual cart items: " + cartPage.getCartProductNames());

        int cartCount = cartPage.getCartItemCount();
        Assert.assertTrue(cartCount >= 1,
            "[ASSERTION] Cart should contain at least 1 line item. Found: " + cartCount);

        logPass("Cart verified. Item count: " + cartCount +
                " | Product '" + expectedProduct + "' is listed.");

        // ── Step 6: Proceed to checkout ───────────────────────
        logStep("Step 6: Proceed to checkout from cart.");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        Assert.assertTrue(checkoutPage.isOnCheckoutPage(),
            "[ASSERTION] Should be on the checkout page after clicking 'Proceed to checkout'.");
        logPass("Navigated to checkout page.");

        // ── Step 7 & 8: Fill billing details + select shipping/payment ──
        logStep("Step 7: Fill billing address from config.");
        CheckoutDetails checkoutDetails = CheckoutDetails.fromConfig();
        checkoutPage.fillBillingAddress(checkoutDetails);
        logPass("Billing details filled: " + checkoutDetails);

        logStep("Step 8: Continue through checkout steps — shipping & payment method.");
        checkoutPage.continueFromBilling();
        checkoutPage.continueFromShipping();
        checkoutPage.selectShippingMethod();
        checkoutPage.selectPaymentMethod();
        checkoutPage.continueFromPaymentInfo();
        logPass("Shipping and payment methods selected.");

        // ── Step 9 & 10: Confirm order + verify success ───────
        logStep("Step 9: Confirm the order.");
        OrderConfirmationPage confirmationPage = checkoutPage.confirmOrder();

        logStep("Step 10: Verify order success message.");
        Assert.assertTrue(confirmationPage.isOrderSuccessful(),
            "[ASSERTION] Order confirmation page should show a success message.");

        String successMsg = confirmationPage.getSuccessMessage();
        Assert.assertFalse(successMsg.isBlank(),
            "[ASSERTION] Success message should not be blank.");

        String orderNumber = confirmationPage.getOrderNumber();
        logPass("Order confirmed! Success message: '" + successMsg
                + "' | Order #: " + (orderNumber != null ? orderNumber : "N/A"));

        // ── Step 11: Logout ───────────────────────────────────
        logStep("Step 11: Return to homepage and logout.");
        homePage = confirmationPage.continueShopping();
        homePage.logout();

        Assert.assertFalse(homePage.isUserLoggedIn(),
            "[ASSERTION] User should be logged out after clicking logout.");
        logPass("Logout successful. E2E purchase flow test completed.");
    }

    // =========================================================
    //  Focused / Isolated Subset Tests
    //  (Useful for debugging specific stages independently)
    // =========================================================

    @Test(
        groups = {"regression"},
        description = "Verify that searching for a product returns relevant results and a product can be selected."
    )
    public void testSearchAndProductNavigation() {
        logStep("Login and search for 'computer'.");
        HomePage homePage = new HomePage().open()
            .clickLoginLink()
            .login(config.getCredentials().getEmail(), config.getCredentials().getPassword());

        SearchResultsPage searchResults = homePage.searchFor("computer");

        Assert.assertTrue(searchResults.isOnSearchResultsPage(),
            "[ASSERTION] Should be on search results page.");
        Assert.assertTrue(searchResults.hasResults(),
            "[ASSERTION] Search for 'computer' should return results.");

        int count = searchResults.getResultCount();
        Assert.assertTrue(count > 0, "[ASSERTION] Result count should be > 0. Got: " + count);

        logStep("Select product and verify product page loads.");
        ProductPage productPage = searchResults.selectProductByName(
            config.getProduct().getExpectedProductName()
        );

        Assert.assertFalse(productPage.getProductName().isBlank(),
            "[ASSERTION] Product name on PDP should not be blank.");

        logPass("Product navigation test passed. Product: " + productPage.getProductName());

        new HomePage().open().logout();
    }

    @Test(
        groups = {"regression"},
        description = "Verify cart state: product is present, count is correct, and cart page loads."
    )
    public void testAddToCartAndVerify() {
        logStep("Login, search, add product to cart.");
        HomePage homePage = new HomePage().open()
            .clickLoginLink()
            .login(config.getCredentials().getEmail(), config.getCredentials().getPassword());

        ProductPage productPage = homePage
            .searchFor(config.getProduct().getSearchKeyword())
            .selectProductByName(config.getProduct().getExpectedProductName());

        productPage.selectDefaultOptions().addToCart();

        logStep("Navigate to cart and verify.");
        CartPage cartPage = homePage.goToCart();

        Assert.assertFalse(cartPage.isCartEmpty(), "[ASSERTION] Cart should not be empty.");
        Assert.assertTrue(cartPage.getCartItemCount() >= 1,
            "[ASSERTION] Cart should have at least 1 item.");
        Assert.assertTrue(
            cartPage.containsProduct(config.getProduct().getExpectedProductName()),
            "[ASSERTION] Expected product not found in cart. Cart contents: " + cartPage.getCartProductNames()
        );

        logPass("Cart verification passed. Cart contains: " + cartPage.getCartProductNames());
        new HomePage().open().logout();
    }

    // =========================================================
    //  Data-Driven Checkout Test
    // =========================================================

    @Test(
        groups = {"regression"},
        description = "Data-driven checkout: verify order completion with different billing details.",
        dataProvider = "checkoutDetailsProvider"
    )
    public void testCheckoutWithDifferentBillingDetails(CheckoutDetails details, String scenario) {
        logStep("Scenario: " + scenario + " | Details: " + details);

        // Login → Add product to cart
        HomePage homePage = new HomePage().open()
            .clickLoginLink()
            .login(config.getCredentials().getEmail(), config.getCredentials().getPassword());

        ProductPage productPage = homePage
            .searchFor(config.getProduct().getSearchKeyword())
            .selectProductByName(config.getProduct().getExpectedProductName());

        productPage.selectDefaultOptions().addToCart();

        // Checkout with provided billing details
        CartPage cartPage = homePage.goToCart();
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        OrderConfirmationPage confirmation = checkoutPage.completeCheckout(details);

        Assert.assertTrue(confirmation.isOrderSuccessful(),
            "[ASSERTION] Order should succeed for scenario: " + scenario);

        logPass("Data-driven checkout passed for scenario: " + scenario);
        new HomePage().open().logout();
    }

    @DataProvider(name = "checkoutDetailsProvider", parallel = false)
    public Object[][] checkoutDetailsProvider() {
        return new Object[][] {
            {
                CheckoutDetails.fromConfig(),
                "Config-based billing details"
            },
            {
                CheckoutDetails.builder()
                    .firstName("Jane").lastName("Smith")
                    .email(config.getCredentials().getEmail())
                    .country("United States").state("New York")
                    .city("New York City").address("999 Broadway")
                    .zip("10001").phone("555-9999").build(),
                "New York billing details"
            }
        };
    }
}
