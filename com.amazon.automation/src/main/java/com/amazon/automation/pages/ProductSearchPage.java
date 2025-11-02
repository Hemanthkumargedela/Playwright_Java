package com.amazon.automation.pages;

import java.util.List;

import com.microsoft.playwright.Page;

public class ProductSearchPage extends BasePage {
	public static final String SearchBox = "#twotabsearchtextbox";
	public static final String SearchButton = "#nav-search-submit-button";
	public static final String SearchResults = "[data-component-type='s-search-result']";
	public static final String Product_Title = "a h2 span";
	public static final String Product_Name = "Xpath=//div[@id='titleSection']//child::span";
	public static final String Product_Price = ".a-price-whole";
	public static final String Sort_DropDown = "#s-result-sort-select";
	public static final String Filter_Brand = "#p_89-title";
	public static final String Results_Count = ".a-size-base-plus";
	
	public ProductSearchPage(Page page) {
		super(page);
	}

	public void searchProduct(String searchTerm) {
		logger.info("Searching for product: " + searchTerm);
		enterText(SearchBox, searchTerm);
		clickElement(SearchButton);
		waitForPageLoad();
	}

	public int getSearchResultsCount() {
		try {
			return page.locator(SearchResults).count();
		} catch (Exception e) {
			logger.error("Failed to get search results count", e);
			return 0;
		}
	}

	public List<String> getProductTitles() {
		return page.locator(Product_Title).allTextContents();
	}

	public void sortResults(String sortOption) {
		logger.info("Sorting results by: " + sortOption);
		page.selectOption(Sort_DropDown, sortOption);
		waitForPageLoad();
	}

	public void clickProductLink() {
		switchToNewTab(Product_Title);
		waitForPageLoad();
	}

	public void verifySearchResults() {
		// TODO Auto-generated method stub
		if (getSearchResultsCount() > 0) {
			logger.info("Search results are displayed");
		} else {
			logger.error("No search results found");
			throw new RuntimeException("No search results found");
		}
	}

	public void verifyProductTitle() {
		Page page = newTab;
		String productTitle = page.locator(Product_Name).textContent();
		if (productTitle != null && !productTitle.isEmpty()) {
			logger.info("Product title is displayed: " + productTitle);
		} else {
			logger.error("Product title is not displayed");
			throw new RuntimeException("Product title is not displayed");
		}
	}

	

}