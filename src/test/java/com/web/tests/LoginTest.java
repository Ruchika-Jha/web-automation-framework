package com.web.tests;

import com.web.framework.pages.LoginPage;
import com.web.framework.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(priority = 1, description = "Verify successful login with valid credentials")
    public void testValidLogin() {
        logger.info("Starting testValidLogin");

        LoginPage loginPage = new LoginPage();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page not displayed");

        ProductsPage productsPage = loginPage.login("standard_user", "secret_sauce");
        Assert.assertTrue(productsPage.isProductsPageDisplayed(), "Products page not displayed after login");

        logger.info("testValidLogin completed successfully");
    }

    @Test(priority = 2, description = "Verify login fails with invalid credentials")
    public void testInvalidLogin() {
        logger.info("Starting testInvalidLogin");

        LoginPage loginPage = new LoginPage();
        loginPage.login("invalid_user", "wrong_password");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message not displayed");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Username and password do not match"),
                "Error message text incorrect");

        logger.info("testInvalidLogin completed successfully");
    }

    @Test(priority = 3, description = "Verify login fails with locked out user")
    public void testLockedOutUser() {
        logger.info("Starting testLockedOutUser");

        LoginPage loginPage = new LoginPage();
        loginPage.login("locked_out_user", "secret_sauce");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message not displayed");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Sorry, this user has been locked out"),
                "Error message text incorrect");

        logger.info("testLockedOutUser completed successfully");
    }

    @Test(priority = 4, description = "Verify login with empty credentials")
    public void testEmptyCredentials() {
        logger.info("Starting testEmptyCredentials");

        LoginPage loginPage = new LoginPage();
        loginPage.clickLoginButton();

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message not displayed");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Username is required"),
                "Error message text incorrect");

        logger.info("testEmptyCredentials completed successfully");
    }
}
