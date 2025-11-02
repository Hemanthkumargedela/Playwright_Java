package com.amazon.automation.utils;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;

public class DebugUtils {
		private static Page page;
    public static void captureScreenshot( String testName) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String screenshotPath = "target/screenshots/" + testName + "_" + timestamp + ".png";
        
        try {
            Files.createDirectories(Paths.get("target/screenshots"));
            page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(screenshotPath)));
            System.out.println("Screenshot saved: " + screenshotPath);
        } catch (Exception e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
        }
    }
    
    public static void captureVideo(BrowserContext context, String testName) {
        if (context.pages().size() > 0) {
            page = context.pages().get(0);
            String videoPath = "target/videos/" + testName + ".webm";
            
            // Video recording is configured at context level
            System.out.println("Video recording available at: " + videoPath);
        }
    }
    
    public static void logPageConsole(Page page) {
        page.onConsoleMessage(msg -> {
            System.out.println("Console " + msg.type() + ": " + msg.text());
        });
    }
}