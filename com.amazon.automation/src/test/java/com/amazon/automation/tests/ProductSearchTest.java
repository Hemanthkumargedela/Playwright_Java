package com.amazon.automation.tests;

import java.awt.AWTException;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.amazon.automation.listeners.ScreenshotListener;
import com.amazon.automation.pages.BasePage;
import com.amazon.automation.pages.ProductSearchPage;
import com.amazon.automation.utils.TestDataProvider;
import com.microsoft.playwright.Page;

@Listeners({ ScreenshotListener.class })
public class ProductSearchTest {
	Page page;
	BasePage basePage = new BasePage(page);
	ProductSearchPage productSearch = new ProductSearchPage(page);
	
	@BeforeClass
	public void setUp() {
		basePage.setup();
		basePage.navigation();
	}
	
	@Test(dataProvider = "searchProduct", dataProviderClass = TestDataProvider.class, priority = 2)
	public void productSearch(String searchProduct, String productName) throws AWTException, InterruptedException {
		System.out.println("Searching for product: " + searchProduct + " with expected name: " + productName+"\n\n");
		//		search the product in the search bar
		productSearch.searchProduct(searchProduct);
		Assert.assertTrue(productSearch.getSearchResultsCount() > 0, "Search results should be displayed");
		Assert.assertTrue(productSearch.getProductTitles().stream()
				.anyMatch(title -> title.toLowerCase().contains(searchProduct.toLowerCase())));

		productSearch.clickProductLink();

}

	

}