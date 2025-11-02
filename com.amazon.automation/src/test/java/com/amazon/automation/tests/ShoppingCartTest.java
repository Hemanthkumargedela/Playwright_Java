package com.amazon.automation.tests;

import java.awt.AWTException;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.amazon.automation.listeners.ScreenshotListener;
import com.amazon.automation.pages.ShoppingCartPage;
import com.microsoft.playwright.Page;

@Listeners({ ScreenshotListener.class })
public class ShoppingCartTest {
	Page page;
	ShoppingCartPage shoppingCartPage = new ShoppingCartPage(page);

	@Test()
	public void ShoppingCart() throws AWTException, InterruptedException {

		shoppingCartPage.verifyInStock();
		shoppingCartPage.addToCart();
		shoppingCartPage.isAddedToCartVisible();
		shoppingCartPage.proceedToCheckout();
		shoppingCartPage.verifyOrderConfirmation();
	}

}