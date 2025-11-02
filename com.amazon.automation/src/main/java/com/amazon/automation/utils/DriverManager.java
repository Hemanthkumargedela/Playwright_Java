package com.amazon.automation.utils;

import com.microsoft.playwright.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.amazon.automation.config.ConfigurationManager;

public class DriverManager {
	public static final Logger logger = LogManager.getLogger();
	public static final ThreadLocal<Browser> browserThreadLocal = new ThreadLocal<>();
	public static final ThreadLocal<BrowserContext> contextThreadLocal = new ThreadLocal<>();
	public static final ThreadLocal<Page> pageThreadLocal = new ThreadLocal<>();
	public static Playwright playwright;
	public static Browser browser;
	public static BrowserContext context;

	public static synchronized Page initializeDriver(String browserName, boolean headless) {
		if (playwright == null) {
			playwright = Playwright.create();
		}
		browser = createBrowser(browserName, headless);
		browserThreadLocal.set(browser); // Set Browser in thread-local

		context = browser.newContext();
		contextThreadLocal.set(context); // Set BrowserContext in thread-local

		Page page = context.newPage();
		pageThreadLocal.set(page); // Set Page in thread-local

		// Configure page timeouts and handlers based on project configuration
		try {
			configurePageSettings(page);
		} catch (Exception e) {
			logger.warn("Failed to configure page settings", e);
		}

		return page;
	}

	public static Page getPage() {
		Page page = pageThreadLocal.get();
		if (page == null) {
			throw new RuntimeException("No browser instance found. Please initialize driver first.");
		}
		return page;
	}

	public static Browser createBrowser(String browserName, boolean headless) {
		Browser browser;
		switch (browserName.toLowerCase()) {
		case "chrome":
			browser = playwright.chromium()
					.launch(new BrowserType.LaunchOptions().setChannel("chrome").setHeadless(headless).setSlowMo(500));
			break;
		case "chromium":
			browser = playwright.chromium()
					.launch(new BrowserType.LaunchOptions().setHeadless(headless).setSlowMo(500));
			break;
		case "firefox":
			browser = playwright.firefox().launch(new BrowserType.LaunchOptions().setHeadless(headless).setSlowMo(500));
			break;
		case "edge":
			browser = playwright.chromium()
					.launch(new BrowserType.LaunchOptions().setChannel("msedge").setHeadless(headless).setSlowMo(500));
			break;
		case "safari":
			browser = playwright.webkit().launch(new BrowserType.LaunchOptions().setHeadless(headless).setSlowMo(500));
			break;
		default:
			logger.warn("Unknown browser: " + browserName + ". Using Chrome as default");
			browser = playwright.chromium()
					.launch(new BrowserType.LaunchOptions().setHeadless(headless).setSlowMo(500));
		}
		return browser;
	}

	public static void configurePageSettings(Page page) {
		int timeoutMs = ConfigurationManager.getTimeout() * 1000;
		page.setDefaultTimeout(timeoutMs);
		page.setDefaultNavigationTimeout(timeoutMs * 2);
		page.onConsoleMessage(msg -> {
			if (msg.type().equals("error")) {
				logger.error("Browser console error: " + msg.text());
			}
		});
		page.onPageError(error -> {
			logger.error("Page error occurred: " + error);
		});
	}

	public static BrowserContext getContext() {
		return contextThreadLocal.get();
	}

	public static Browser getBrowser() {
		return browserThreadLocal.get();
	}

	public static void takeScreenshot(String testName) {
		try {
			Page page = getPage();
			String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
			String screenshotPath = "target/screenshots/" + testName + "_" + timestamp + ".png";

			// Ensure the screenshots directory exists
			Files.createDirectories(java.nio.file.Paths.get("target/screenshots"));

			page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(screenshotPath)).setFullPage(true));
			logger.info("Screenshot saved: " + screenshotPath);
		} catch (Exception e) {
			logger.error("Failed to take screenshot", e);
		}
	}

	public static void closeDriver() {
		try {
			Page page = pageThreadLocal.get();
			if (page != null) {
				page.close();
				pageThreadLocal.remove();
			}
			BrowserContext context = contextThreadLocal.get();
			if (context != null) {
				context.close();
				contextThreadLocal.remove();
			}
			Browser browser = browserThreadLocal.get();
			if (browser != null) {
				browser.close();
				browserThreadLocal.remove();
			}
			logger.info("Browser closed successfully");
		} catch (Exception e) {
			logger.error("Error closing browser", e);
		}
	}

	public static void closePlaywright() {
		try {
			if (playwright != null) {
				playwright.close();
				playwright = null;
			}
		} catch (Exception e) {
			logger.error("Error closing Playwright", e);
		}
	}

}