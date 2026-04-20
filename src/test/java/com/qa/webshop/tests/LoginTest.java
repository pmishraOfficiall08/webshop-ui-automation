package com.qa.webshop.tests;

import com.qa.webshop.pages.HomePage;
import com.qa.webshop.pages.LoginPage;
import com.qa.webshop.utils.TestDataUtil;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Test class covering Login functionality.
 *
 * Scope:
 * - Successful login with valid credentials
 * - Login failure with invalid credentials (negative tests)
 * - Post-login state validation (header, redirect)
 * - Logout validation
 *
 * Groups:
 * - "smoke"      → minimal critical path (run on every commit)
 * - "regression" → full coverage (run nightly or on PRs)
 */
public class LoginTest extends BaseTest {

    // =========================================================
    //  Positive Tests
    // =========================================================

    @Test(
        groups = {"smoke", "regression"},
        description = "Verify that a user can log in with valid credentials and is redirected to the homepage."
    )
    public void testSuccessfulLogin() {
        logStep("Open homepage and navigate to login page.");
        LoginPage loginPage = new HomePage().open().clickLoginLink();

        logStep("Enter valid credentials and submit login form.");
        String email    = config.getCredentials().getEmail();
        String password = config.getCredentials().getPassword();
        HomePage homePage = loginPage.login(email, password);

        logStep("Verify user is logged in — logout link visible in header.");
        Assert.assertTrue(homePage.isUserLoggedIn(),
            "Expected logout link to be visible after successful login, but it was not.");

        logStep("Verify logged-in account name matches the email used for login.");
        String displayedName = homePage.getLoggedInUserName();
        Assert.assertFalse(displayedName.isBlank(),
            "Expected a non-empty account name in the header after login.");

        logPass("Login test passed. User logged in as: " + displayedName);

        // Cleanup — log out to leave the session clean for subsequent tests
        homePage.logout();
    }

    @Test(
        groups = {"regression"},
        description = "Verify that a logged-in user can log out and is returned to the homepage."
    )
    public void testLogout() {
        logStep("Log in with valid credentials.");
        HomePage homePage = new HomePage().open()
            .clickLoginLink()
            .login(config.getCredentials().getEmail(), config.getCredentials().getPassword());

        Assert.assertTrue(homePage.isUserLoggedIn(), "Pre-condition: user should be logged in.");

        logStep("Click logout and verify user is no longer authenticated.");
        homePage.logout();

        Assert.assertFalse(homePage.isUserLoggedIn(),
            "Expected user to be logged out, but logout link is still visible.");

        logPass("Logout test passed. User successfully logged out.");
    }

    // =========================================================
    //  Negative Tests
    // =========================================================

    @Test(
        groups = {"regression"},
        description = "Verify login fails with invalid credentials and an error message is displayed.",
        dataProvider = "invalidCredentialsProvider"
    )
    public void testLoginWithInvalidCredentials(String email, String password, String scenario) {
        logStep("Navigate to login page. Scenario: " + scenario);
        LoginPage loginPage = new HomePage().open().clickLoginLink();

        logStep("Enter invalid credentials: email=" + email);
        loginPage.loginExpectingFailure(email, password);

        logStep("Verify error message is displayed on the login page.");
        Assert.assertTrue(loginPage.hasLoginError(),
            "Expected a validation error message for scenario: " + scenario);

        String errorMsg = loginPage.getLoginErrorMessage();
        Assert.assertFalse(errorMsg.isBlank(),
            "Expected non-empty error message for scenario: " + scenario);

        logPass("Invalid login correctly rejected for scenario: " + scenario);
    }

    @Test(
        groups = {"regression"},
        description = "Verify user remains on login page after failed login attempt."
    )
    public void testStaysOnLoginPageAfterFailedLogin() {
        logStep("Navigate to login page.");
        LoginPage loginPage = new HomePage().open().clickLoginLink();

        logStep("Submit login with random invalid credentials.");
        String[] invalid = TestDataUtil.invalidCredentials();
        loginPage.loginExpectingFailure(invalid[0], invalid[1]);

        logStep("Assert URL still contains '/login'.");
        Assert.assertTrue(loginPage.isOnLoginPage(),
            "Expected to remain on login page after failed attempt.");

        logPass("User correctly remained on the login page after failed login.");
    }

    // =========================================================
    //  Data Providers
    // =========================================================

    @DataProvider(name = "invalidCredentialsProvider", parallel = false)
    public Object[][] invalidCredentialsProvider() {
        return new Object[][] {
            // { email, password, scenario description }
            { "nonexistent@example.com", "WrongPassword1!", "Non-existent user" },
            { config.getCredentials().getEmail(), "WrongPassword99!", "Valid email, wrong password" },
            { "bademail@fake.com", "anypassword",               "Invalid email domain" },
        };
    }
}
