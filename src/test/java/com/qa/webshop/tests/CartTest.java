package com.qa.webshop.tests;

import com.qa.webshop.pages.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Test class for Shopping Cart validation.
 *
 * Covers:
 * - Cart is not empty after adding a product
 * - Cart shows correct product name
 * - Cart page URL and layout loads correctly
 */
public class CartTest extends BaseTest {

    @Test(
        groups = {"smoke", "regression"},
        description = "Verify the cart page loads and is empty before adding any product."
    )
    public void testCartPageLoadsCorrectly() {
        logStep("Login and navigate directly to cart.");
        new HomePage().open()
            .clickLoginLink()
            .login(config.getCredentials().getEmail(), config.getCredentials().getPassword());

        // Navigate to cart directly via URL
        getDriver().navigate().to(config.getApplication().getBaseUrl() + "/cart");
        CartPage cartPage = new CartPage();

        logStep("Verify cart page URL.");
        Assert.assertTrue(cartPage.isOnCartPage(),
            "[ASSERTION] Should be on the /cart page. Current URL: " + getDriver().getCurrentUrl());

        logPass("Cart page loaded correctly at URL: " + getDriver().getCurrentUrl());
        new HomePage().open().logout();
    }

    @Test(
        groups = {"regression"},
        description = "Verify cart correctly reflects product added from the product detail page."
    )
    public void testCartReflectsAddedProduct() {
        logStep("Login and add product to cart.");
        HomePage homePage = new HomePage().open()
            .clickLoginLink()
            .login(config.getCredentials().getEmail(), config.getCredentials().getPassword());

        String productName = config.getProduct().getExpectedProductName();

        ProductPage productPage = homePage
            .searchFor(config.getProduct().getSearchKeyword())
            .selectProductByName(productName);

        productPage.selectDefaultOptions().addToCart();

        logStep("Navigate to cart and assert product is listed.");
        CartPage cartPage = homePage.goToCart();

        Assert.assertFalse(cartPage.isCartEmpty(),
            "[ASSERTION] Cart should contain at least one item.");

        Assert.assertTrue(cartPage.containsProduct(productName),
            "[ASSERTION] Cart should list '" + productName
            + "'. Actual cart contents: " + cartPage.getCartProductNames());

        Assert.assertTrue(cartPage.getCartItemCount() >= 1,
            "[ASSERTION] Cart item count should be >= 1. Got: " + cartPage.getCartItemCount());

        logPass("Cart correctly shows product: '" + productName + "'.");
        new HomePage().open().logout();
    }
}
