package com.amazon.automation.pages;

import com.microsoft.playwright.Page;

public class LoginPage extends BasePage {
	public LoginPage(Page page) {
		super(page);
	}

	public static final String EMAIL_INPUT = "#ap_email_login";
	public static final String PASSWORD_INPUT = "#ap_password";
	public static final String CONTINUE_BUTTON = "#continue";
	public static final String SIGN_IN_BUTTON = "#signInSubmit";
	public static final String ACCOUNT_MENU = "#nav-link-accountList";
//    public static final String ACCOUNT_MENU = "//div[@id='nav-link-accountList']//button";
	public static final String SIGN_OUT_LINK = "#nav-item-signout";
	public static final String ERROR_MESSAGE = ".a-alert-error";

	public void navigations() {
		navigation();
	}

	public void navigateToLogin() {
		logger.info("Navigating to login page");

		clickElement(ACCOUNT_MENU);
		waitForPageLoad();
	}

	public void enterEmail(String email) {
		logger.info("Entering email: " + email);

		enterText(EMAIL_INPUT, email);
		clickElement(CONTINUE_BUTTON);
		waitForPageLoad();
	}

	public void enterPassword(String password) {
		logger.info("Entering password");
		enterText(PASSWORD_INPUT, password);
		waitForPageLoad();
	}

	public void clickSignIn() {
		logger.info("Clicking sign in button");
		clickElement(SIGN_IN_BUTTON);
		waitForPageLoad();
		waitForSelector(ACCOUNT_MENU);

	}

	public boolean isLoggedIn() {
		try {
			return isElementVisible(ACCOUNT_MENU) && getElementText(ACCOUNT_MENU).contains("Hello");
		} catch (Exception e) {
			return true;
		}
	}

	public String getErrorMessage() {
		if (isElementVisible(ERROR_MESSAGE)) {
			return getElementText(ERROR_MESSAGE);
		}
		return "";
	}

	public void logout() {
		if (isLoggedIn()) {
			logger.info("Logging out user");
			hoverAndClick(ACCOUNT_MENU, SIGN_OUT_LINK);
			waitForPageLoad();
		}
	}
}
