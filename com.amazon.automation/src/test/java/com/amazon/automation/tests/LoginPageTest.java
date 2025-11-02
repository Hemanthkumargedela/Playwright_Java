package com.amazon.automation.tests;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.amazon.automation.listeners.ScreenshotListener;
import com.amazon.automation.pages.LoginPage;
import com.amazon.automation.utils.DriverManager;
import com.amazon.automation.utils.TestDataProvider;
import com.microsoft.playwright.Page;

@Listeners({ ScreenshotListener.class })
public class LoginPageTest {
	Page page;
	LoginPage loginPage = new LoginPage(page);

	@BeforeClass
	public void setUp() {
		loginPage.setup();
		loginPage.navigations();
	}

	@Test(dataProvider = "loginCredentials", dataProviderClass = TestDataProvider.class)
	public void testValidLogin(String email, String password, String expectedResult) {

		// Debug output to verify data provider values are passed in
		System.out.println("[DataProvider] email='" + email + "', password='" + password + "', expected='" + expectedResult + "'");

		// Clear test steps with proper assertions
		loginPage.navigateToLogin();
		loginPage.enterEmail(email);
		loginPage.enterPassword(password);
		loginPage.clickSignIn();

		// Assertion based on expected result
		if ("success".equals(expectedResult)) {
			Assert.assertTrue(loginPage.isLoggedIn(), "Login should succeed with valid credentials");
		} else {
			Assert.assertFalse(loginPage.getErrorMessage().isEmpty(), "Error message should be displayed");
		}
	}
	

	@AfterClass
	public void tearDown() {
		if (loginPage != null && loginPage.isLoggedIn()) {
			loginPage.logout();
		}
		DriverManager.closeDriver();
	}
}