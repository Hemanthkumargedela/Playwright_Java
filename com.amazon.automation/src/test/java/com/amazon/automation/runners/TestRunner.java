package com.amazon.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;

@Listeners({ io.qameta.allure.testng.AllureTestNg.class })
@CucumberOptions(features = "src/test/resources/features", glue = {
		"com.amazon.automation.stepdefinitions" }, plugin = { "pretty", "html:target/cucumber-reports/Cucumber.html",
				"json:target/cucumber-reports/Cucumber.json",
				"junit:target/cucumber-reports/Cucumber.xml" }, monochrome = true,

		tags = "@Order"

)
public class TestRunner extends AbstractTestNGCucumberTests {

	@Override
	@DataProvider(parallel = true)
	public Object[][] scenarios() {
		return super.scenarios();
	}
}