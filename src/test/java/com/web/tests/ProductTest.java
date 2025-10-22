package com.web.tests;

import com.web.framework.pages.LoginPage;
import com.web.framework.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ProductTest extends BaseTest {

    private ProductsPage productsPage;

    @BeforeMethod
    public void loginBeforeTest() {
        LoginPage loginPage = new LoginPage();
        productsPage = loginPage.login("standard_user", "secret_sauce");
    }

    @Test(priority = 1, description = "Verify products page displays after login")
    public void testProductsPageDisplay() {
        logger.info("Starting testProductsPageDisplay");

        Assert.assertTrue(productsPage.isProductsPageDisplayed(), "Products page not displayed");
        Assert.assertTrue(productsPage.getProductCount() > 0, "No products displayed");

        logger.info("testProductsPageDisplay completed successfully");
    }

    @Test(priority = 2, description = "Verify adding product to cart")
    public void testAddProductToCart() {
        logger.info("Starting testAddProductToCart");

        productsPage.addFirstProductToCart();
        Assert.assertEquals(productsPage.getCartBadgeCount(), "1", "Cart badge count incorrect");

        logger.info("testAddProductToCart completed successfully");
    }

    @Test(priority = 3, description = "Verify logout functionality")
    public void testLogout() {
        logger.info("Starting testLogout");

        productsPage.logout();

        LoginPage loginPage = new LoginPage();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Not redirected to login page after logout");

        logger.info("testLogout completed successfully");
    }
}
