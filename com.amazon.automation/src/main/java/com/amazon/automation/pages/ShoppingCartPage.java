package com.amazon.automation.pages;

import static org.testng.Assert.assertTrue;

import java.awt.AWTException;

import com.amazon.automation.utils.DriverManager;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

public class ShoppingCartPage extends BasePage {

	public static final String AddedToCartMessage = "Added to cart";
	public static final String InStock = "In Stock";
	public static final String ProceedtoCheckOut = "Proceed to checkout";
	private static final String addToCartButton = "//div[@id='desktop_qualifiedBuyBox']//input[@id='add-to-cart-button']";

	public ShoppingCartPage(Page page) {
		super(page);
	}

//	public void addToCart() {
//		logger.info("Adding item to cart");
//		clickElement(addToCartButton);
//		waitForPageLoad();
//	}
//
//	public void navigateToCart() {
//		logger.info("Navigating to cart");
//		clickElement(CART_ICON);
//		waitForPageLoad();
//	}
//
//	public int getCartItemCount() {
//		try {
//			String countText = getElementText(CART_COUNT);
//			return Integer.parseInt(countText);
//		} catch (Exception e) {
//			logger.error("Failed to get cart count", e);
//			return 0;
//		}
//	}
//
//	public void updateQuantity(int itemIndex, String quantity) {
//		logger.info("Updating quantity for item " + itemIndex + " to " + quantity);
//		String quantitySelector = CART_ITEM + ":nth-child(" + (itemIndex + 1) + ") " + ITEM_QUANTITY;
//		page.selectOption(quantitySelector, quantity);
//		waitForPageLoad();
//	}
//
//	public void removeItem(int itemIndex) {
//		logger.info("Removing item " + itemIndex + " from cart");
//		String deleteSelector = CART_ITEM + ":nth-child(" + (itemIndex + 1) + ") " + DELETE_ITEM;
//		clickElement(deleteSelector);
//		waitForPageLoad();
//	}
//
//	public String getCartTotal() {
//		return getElementText(CART_TOTAL);
//	}
//
//	public void proceedToCheckout() {
//		logger.info("Proceeding to checkout");
//		clickElement(ProceedtoCheckOut);
//		waitForPageLoad();
//	}
	public void verifyInStock() {
		Page page = newTab;
		logger.info("Verifying if product is in stock");
		Locator inStockLocator = page.getByText(InStock).first();
		assertTrue(inStockLocator.isVisible(), "\nIn Stock indicator should be visible");
		System.out.println("In Stock indicator is visible " + inStockLocator.textContent());
		logger.info("Product is in stock");
		page.waitForLoadState();
	}

	public void addToCart() throws AWTException {
		Page page = newTab;
		page.waitForLoadState(LoadState.NETWORKIDLE); // ensure page fully loaded
		logger.info("Adding product to cart");
		try {
			Locator addBtn = page.locator(addToCartButton).first();
			// Wait for the add to cart button to be visible (up to 60s)
			page.waitForSelector(addToCartButton,
					new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

			addBtn.scrollIntoViewIfNeeded();
			addBtn.click();
			logger.info("Clicked on Add to Cart button");
		} catch (Exception e) {
			logger.error("Failed to click Add to Cart button", e);
			try {
				DriverManager.takeScreenshot("add_to_cart_click_failure");
			} catch (Exception ex) {
				logger.error("Screenshot capture failed", ex);
			}
			throw new RuntimeException("Add to Cart failed", e);
		}
	}

	public void isAddedToCartVisible() throws InterruptedException {
		Page page = newTab;
		page.waitForLoadState(LoadState.NETWORKIDLE);
		logger.info("Verifying if 'Added to Cart' message is visible");
		String xpath = "//div[@id='hctp-attach-side-sheet']//*[contains(text(),'" + AddedToCartMessage + "')]";
		try {
			// Wait explicitly for the element to be present and visible (longer timeout)
			page.waitForSelector(xpath,
					new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(60000));

			Locator addedToCartMessage = page.locator(xpath).first();
			assertTrue(addedToCartMessage.isVisible(), "'Added to Cart' message should be visible");
			logger.info("'Added to Cart' message is visible");

			page.locator("//div[@id='attach-cart-info-content']//input[@type='submit']").first().click();
			logger.info("Clicked on Cart button to view cart");
		} catch (Exception e) {
			logger.error("'Added to Cart' message not visible or error occurred", e);
			// capture screenshot for debugging
			try {
				DriverManager.takeScreenshot("added_to_cart_failure");
			} catch (Exception ex) {
				logger.error("Failed to capture screenshot after add-to-cart failure", ex);
			}
			throw e;
		}
	}

	public void proceedToCheckout() {
		Page page = newTab;
		logger.info("Proceeding to checkout");
		Locator proceedToCheckoutButton = page
				.locator("//input[@name='proceedToRetailCheckout' and @value='" + ProceedtoCheckOut + "']");

		proceedToCheckoutButton.click();
		logger.info("Clicked on Proceed to Checkout button");
		waitForPageLoad();
	}

	public void verifyOrderConfirmation() {
		logger.info("Verifying order confirmation page");

		Locator orderConfirmationMessage = page.getByText("Select a payment method");
		assertTrue(orderConfirmationMessage.isVisible(), "Order confirmation message should be visible");
	}
}
