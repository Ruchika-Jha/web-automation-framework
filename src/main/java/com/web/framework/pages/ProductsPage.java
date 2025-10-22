package com.web.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class ProductsPage extends BasePage {

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(className = "inventory_item")
    private List<WebElement> productItems;

    @FindBy(className = "shopping_cart_link")
    private WebElement cartIcon;

    @FindBy(className = "shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(xpath = "//button[text()='Add to cart']")
    private List<WebElement> addToCartButtons;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement menuButton;

    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    public boolean isProductsPageDisplayed() {
        return isDisplayed(pageTitle) && getText(pageTitle).equals("Products");
    }
        // Utility to dismiss password change pop-up if present
        private void dismissPasswordChangePopupIfPresent() {
            try {
                // Example: assume pop-up has id 'password-change-popup' and close button with class 'close-btn'
                if (driver.findElements(By.id("password-change-popup")).size() > 0) {
                    WebElement closeBtn = driver.findElement(By.cssSelector("#password-change-popup .close-btn"));
                    if (closeBtn.isDisplayed() && closeBtn.isEnabled()) {
                        closeBtn.click();
                        logger.info("Password change pop-up dismissed");
                    }
                }
            } catch (Exception e) {
                logger.debug("No password change pop-up to dismiss or error occurred: {}", e.getMessage());
            }
        }

    public int getProductCount() {
        return productItems.size();
    }

    public void addFirstProductToCart() {
        logger.info("Adding first product to cart");
        if (!addToCartButtons.isEmpty()) {
            click(addToCartButtons.get(0));
            dismissPasswordChangePopupIfPresent();
            waitForCartBadgeToAppear();
        }
    }

    private void waitForCartBadgeToAppear() {
        try {
            // First, wait for badge to be added to DOM (it doesn't exist initially)
            wait.until(ExpectedConditions.presenceOfElementLocated(
                By.className("shopping_cart_badge")));

            // Then wait for it to be visible
            waitForElement(cartBadge);
            logger.info("Cart badge appeared successfully");
        } catch (Exception e) {
            logger.warn("Cart badge did not appear within timeout: {}", e.getMessage());
            throw e;  // Re-throw to fail test with proper error message
        }
    }

    public void clickCart() {
        click(cartIcon);
    }

    public String getCartBadgeCount() {
        try {
            if (isDisplayed(cartBadge)) {
                String count = getText(cartBadge).trim();
                logger.info("Cart badge count: {}", count);
                return count;
            }
        } catch (Exception e) {
            logger.debug("Cart badge not displayed: {}", e.getMessage());
        }
        return "0";
    }

    public void logout() {
    logger.info("Logging out");
    click(menuButton);
    // Dismiss password change pop-up if present
    dismissPasswordChangePopupIfPresent();
    // Wait for logout link to be clickable using locator, then click
    wait.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link"))).click();
    }

    // Utility to dismiss password change pop-up if present
}
