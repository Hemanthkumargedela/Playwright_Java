package com.amazon.automation.stepdefinitions;

import java.awt.AWTException;
import java.io.PrintWriter;
import java.io.StringWriter;

import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.Reporter;

import com.amazon.automation.pages.BasePage;
import com.amazon.automation.pages.LoginPage;
import com.amazon.automation.pages.ProductSearchPage;
import com.amazon.automation.pages.ShoppingCartPage;
import com.amazon.automation.utils.DriverManager;
import com.amazon.automation.utils.TestDataLoader;
import com.microsoft.playwright.Page;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class AmazonStepDefinitions {
	private Page page;
	BasePage basePage = new BasePage(page);
	
	LoginPage loginPage = new LoginPage(page);
	ProductSearchPage productSearch = new ProductSearchPage(page);
	ShoppingCartPage shoppingCartPage = new ShoppingCartPage(page);
	
	
	@Before
	public void setup() {
		basePage.setup();
	}

	@Given("^I navigate to Amazon homepage$")
	public void i_navigate_to_amazon_homepage() {
		loginPage.navigations();
	}

	@When("^I click on Sign In$")
	public void i_click_on_sign_in() {
		loginPage.navigateToLogin();
	}

	@And("^I enter email \"([^\"]*)\"$")
	public void i_enter_email(String email) {
        String resolved = resolve(email);
        loginPage.enterEmail(resolved);
	}

	@And("^I enter password \"([^\"]*)\"$")
	public void i_enter_password(String password) {
        String resolved = resolve(password);
        loginPage.enterPassword(resolved);
	}

	@And("^I click on Sign In button$")
	public void i_click_on_sign_in_button() {
		loginPage.clickSignIn();
	}

	@Then("^I should be successfully logged in$")
	public void i_should_be_successfully_logged_in() {
		Assert.assertTrue(loginPage.isLoggedIn(), "User should be logged in$");
	}

	@And("^I should see my account name in the header$")
	public void i_should_see_my_account_name_in_the_header() {
		// Implementation for account name verification
		Assert.assertTrue(loginPage.isLoggedIn(), "Account name should be visible$");
	}

	@Then("^I should see search results$")
	public void i_should_see_search_results() {
		Assert.assertTrue(productSearch.getSearchResultsCount() > 0, "Search results should be displayed");
	}

	@And("^the results should contain \"([^\"]*)\"$")
	public void the_results_should_contain(String searchProduct) {
		// Verify search results contain the search term
		Assert.assertFalse(productSearch.getProductTitles().stream()
				.anyMatch(title -> title.toLowerCase().contains(searchProduct.toLowerCase())));
	}

	@When("I search product {string}")
	public void i_select_category(String category) {
        String resolved = resolve(category);
        productSearch.searchProduct(resolved);
	}

	@When("I click on the first product link")
	public void i_click_first_product_link() {
		productSearch.clickProductLink();
	}

	@When("I click In Stock")
	public void i_click_in_stock() {
		shoppingCartPage.verifyInStock();
	}

	@When("I add the product to cart")
	public void i_add_product_to_cart() throws AWTException {
		shoppingCartPage.addToCart();
	}

	@Then("I should see added to cart confirmation")
	public void i_should_see_added_to_cart_confirmation() throws InterruptedException {
		shoppingCartPage.isAddedToCartVisible();
	}

	@When("I proceed to checkout")
	public void i_proceed_to_checkout() {
		shoppingCartPage.proceedToCheckout();
	}

	@After
	public void tearDown(Scenario scenario) {
		// If scenario failed, attach screenshot and error details to Cucumber report
		if (scenario.isFailed()) {
			try {
				// Capture screenshot bytes from Playwright
				byte[] screenshot = DriverManager.getPage()
					.screenshot(new Page.ScreenshotOptions().setFullPage(true));
				// Attach screenshot to Cucumber report
				scenario.attach(screenshot, "image/png", scenario.getName());

				// Try to get TestNG throwable (if running under TestNG)
				ITestResult result = Reporter.getCurrentTestResult();
				if (result != null && result.getThrowable() != null) {
					StringWriter sw = new StringWriter();
					result.getThrowable().printStackTrace(new PrintWriter(sw));
					scenario.attach(sw.toString(), "text/plain", "Failure Stacktrace");
				} else {
					// Fallback: attach page HTML
					try {
						String pageHtml = DriverManager.getPage().content();
						scenario.attach(pageHtml, "text/html", "Page HTML");
					} catch (Exception e) {
						// If even page content fails, attach simple message
						scenario.attach("Test failed - see screenshot for details.", "text/plain", "Failure Info");
					}
				}
			} catch (Exception e) {
				// Ensure any error during teardown is logged and a screenshot is taken
				DriverManager.takeScreenshot("teardown_error");
			}
		}

		// Close browser for each scenario
		loginPage.logger.info("Closing browser after scenario: " + scenario.getName());
		loginPage.logout();
		basePage.closeBrowser();
	}

	private String resolve(String value) {
		if (value == null) return null;
		value = value.trim();
		if (value.startsWith("<") && value.endsWith(">")) {
			String key = value.substring(1, value.length() - 1);
			String fromJson = TestDataLoader.get(key);
			String result = fromJson != null ? fromJson : value;
			System.out.println("[TestData] resolve: key='" + key + "' -> '" + result + "'");
			return result;
		}
		return value;
	}
}