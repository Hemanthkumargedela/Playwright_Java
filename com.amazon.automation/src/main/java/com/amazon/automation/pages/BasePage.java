package com.amazon.automation.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.amazon.automation.config.ConfigurationManager;
import com.amazon.automation.utils.DriverManager;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

public class BasePage {
	public static final Logger logger = LogManager.getLogger();
	public static Page page;
	public static Page newTab;
	@SuppressWarnings("static-access")
	public BasePage(Page page) {
		this.page = page;
	}

	public void setup() {
		page = DriverManager.initializeDriver(ConfigurationManager.getBrowser(), ConfigurationManager.isHeadless());
	}
	
	public void navigation() {
		logger.info("Navigating to base URL: " + ConfigurationManager.getBaseUrl());
		// Navigate and wait for default load state. DriverManager sets larger timeouts.
		page.navigate(ConfigurationManager.getBaseUrl());
		page.waitForLoadState();
	}

	public void closeBrowser() {
		logger.info("Closing browser");
		DriverManager.closeDriver();
		logger.info("Closing Playwright");
		DriverManager.closePlaywright();
	}

	public void clickElement(String selector) {
		logger.info("Clicking element: " + selector);
		clickElementWithRetry(selector, 3);
	}

	public void clickElementWithRetry(String selector, int maxRetries) {
		for (int i = 0; i < maxRetries; i++) {
			try {
				logger.info("Attempting to click element: " + selector + " (Attempt " + (i + 1) + ")");
				waitForElementWithRetry(selector, 2);
				page.waitForFunction(
						"selector => { const element = document.querySelector(selector); return element && element.offsetHeight > 0; }",
						selector);
				page.click(selector);
				logger.info("Successfully clicked element: " + selector);
				return;
			} catch (Exception e) {
				logger.warn("Click attempt " + (i + 1) + " failed for element: " + selector);
				if (i == maxRetries - 1) {
					logger.error("All click attempts failed for element: " + selector, e);
					DriverManager.takeScreenshot("click_failure_" + selector.replace("#", "").replace(".", ""));
					throw new RuntimeException("Element click failed after " + maxRetries + " attempts: " + selector,
							e);
				}
			}
			page.waitForTimeout(1000);
		}
	}

	public void waitForElementWithRetry(String selector, int maxRetries) {
		int timeoutMs = ConfigurationManager.getTimeout() * 1000;
		for (int i = 0; i < maxRetries; i++) {
			try {
				page.waitForSelector(selector,
					new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(timeoutMs));
				return;
			} catch (Exception e) {
				if (i == maxRetries - 1)
					throw e;
			}
			page.waitForTimeout(1000);
		}
	}

	public void enterText(String selector, String text) {
		performActionWithLogging("Enter text in " + selector, () -> {
			try {
				waitForElementWithRetry(selector, 2);
				page.fill(selector, ""); // Clear existing text
				page.fill(selector, text);
				String actualText = page.inputValue(selector);
				if (!text.equals(actualText)) {
					logger.warn("Text verification failed. Expected: " + text + ", Actual: " + actualText);
				}
			} catch (Exception e) {
				logger.error("Failed to enter text in element: " + selector, e);
				DriverManager.takeScreenshot("text_input_failure_" + selector.replace("#", "").replace(".", ""));
				throw new RuntimeException("Text input failed: " + selector, e);
			}
		});
	}

	public String getElementText(String selector) {
		try {
			logger.info("Getting text from element: " + selector);
			page.waitForSelector(selector);
			String text = page.textContent(selector);
			logger.info("Retrieved text: " + text);
			return text != null ? text.trim() : "";
		} catch (Exception e) {
			logger.error("Failed to get text from element: " + selector, e);
			throw new RuntimeException("Get text failed: " + selector, e);
		}
	}

	public boolean isElementVisible(String selector) {
		try {
			return page.isVisible(selector);
		} catch (Exception e) {
			logger.error("Error checking element visibility: " + selector, e);
			return false;
		}
	}

	public void waitForPageLoad() {
		page.waitForLoadState();
		logger.info("Page load completed");
	}
	void waitForSelector(String selector) {
		int timeoutMs = ConfigurationManager.getTimeout() * 1000;
		page.waitForSelector(selector, new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(timeoutMs));
	}

	public void clickElementWhenReady(String selector) {
		Locator locator = page.locator(selector);
		locator.waitFor();
		locator.click();
	}

	public void performActionWithLogging(String action, Runnable operation) {
		logger.info("Starting: " + action);
		long startTime = System.currentTimeMillis();
		try {
			operation.run();
			long duration = System.currentTimeMillis() - startTime;
			logger.info("Completed: " + action + " (Duration: " + duration + "ms)");
		} catch (Exception e) {
			long duration = System.currentTimeMillis() - startTime;
			logger.error("Failed: " + action + " (Duration: " + duration + "ms)", e);
			throw e;
		}
	}

	public void waitForAjaxToComplete() {
		logger.info("Waiting for AJAX requests to complete");
		int timeoutMs = ConfigurationManager.getTimeout() * 1000;
		page.waitForFunction("() => { return window.jQuery && jQuery.active == 0; }",
				new Page.WaitForFunctionOptions().setTimeout(timeoutMs));
	}

	public void scrollToElement(String selector) {
		logger.info("Scrolling to element: " + selector);
		page.locator(selector).scrollIntoViewIfNeeded();
		page.waitForTimeout(500);
	}

	public void hoverAndClick(String menu, String element) {
		logger.info("Hovering to element");
		// Hover the menu
		Locator element1 = page.locator(menu).first();
		element1.hover();
		
		logger.info("Clicked on element");
		// Now click the button/link that appears after hover
		Locator element2 = page.locator(element).first();
		element2.click();
	}

	public void switchBackToHomeTab() {
		// Switch back to original page if needed
		page.bringToFront();
		logger.info("Switched back to original tab: " + page.url());
		System.out.println("Original page title: " + page.title());
	}

	public void switchToNewTab(String Selector) {
		
		// Wait for the new popup window after clicking the element that opens it
		newTab = page.waitForPopup(() -> {
			page.click(Selector); // replace with your element selector
		});

		// Switch to new window: interact with newPage as needed.
		newTab.waitForLoadState();
		logger.info("Switched to new tab: " + page.url());
		System.out.println("New tab title: " + newTab.title());
		
	}
}