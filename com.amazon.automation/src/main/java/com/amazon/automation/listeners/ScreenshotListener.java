package com.amazon.automation.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.amazon.automation.utils.DriverManager;

public class ScreenshotListener implements ITestListener {
	private static final Logger logger = LogManager.getLogger();

	DriverManager driverManager = new DriverManager();

	@Override
	public void onTestFailure(ITestResult result) {
		logger.info("Test failed: " + result.getMethod().getMethodName());

		try {
			// Take screenshot on failure
			String testName = result.getMethod().getMethodName();
			DriverManager.takeScreenshot(testName + "_FAILED");

			// Log failure details
			logger.error(""
					+ ": " + result.getThrowable().getMessage());

		} catch (Exception e) {
			logger.error("Failed to capture screenshot on test failure", e);
			logger.error("Could not take screenshot due to: " + e.getMessage());
		
			
		}
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		logger.info("Test passed: " + result.getMethod().getMethodName());
	}

	@Override
	public void onTestStart(ITestResult result) {
		logger.info("Starting test: " + result.getMethod().getMethodName());
	}
}