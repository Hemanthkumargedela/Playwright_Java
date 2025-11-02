package com.amazon.automation.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TestRetryAnalyzer implements IRetryAnalyzer {
    private static final Logger logger = LogManager.getLogger();
    private int retryCount = 0;
    private static final int maxRetryCount = 2;
    
    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < maxRetryCount) {
            retryCount++;
            logger.info("Retrying test: " + result.getMethod().getMethodName() + 
                       " (Attempt " + (retryCount + 1) + " of " + (maxRetryCount + 1) + ")");
            return true;
        }
        return false;
    }
}