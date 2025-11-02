package com.amazon.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.DataProvider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TestDataProvider {
	private static final Logger logger = LogManager.getLogger();
	private static final ObjectMapper objectMapper = new ObjectMapper();

	@DataProvider(name = "loginCredentials")
	public static Object[][] getLoginCredentials() {
		// Explicit order to ensure TestNG parameters map correctly to JSON fields
		return getTestData(System.getProperty("user.dir") + "/src/test/resources/testdata/loginData.json",
				"loginCredentials", new String[] { "email", "password", "expectedResult" });
	}

	@DataProvider(name = "searchProduct")
	public static Object[][] getSearchTerms() {
		// Explicit order to ensure TestNG parameters map correctly to JSON fields
		return getTestData(System.getProperty("user.dir") + "/src/test/resources/testdata/searchData.json",
				"searchProduct", new String[] { "searchProduct", "productName" });
	}
	
	public static JsonNode getConfigData(String configFile) {
		try {
			return objectMapper
					.readTree(new File(System.getProperty("user.dir") + "/src/test/resources/config/" + configFile));
		} catch (IOException e) {
			logger.error("Failed to load config data: " + configFile, e);
			throw new RuntimeException("Config loading failed", e);
		}
	}

	// Helper to load JSON either from absolute path or classpath (src/test/resources)
	private static JsonNode loadJson(String filePath) throws IOException {
		File f = new File(filePath);
		if (f.exists()) {
			logger.info("Loading JSON from filesystem: " + filePath);
			return objectMapper.readTree(f);
		}

		// Fallback to classpath resource (works when running from IDE or packaged contexts)
		// Try to find the path starting from testdata/ or config/
		String resourcePath = null;
		int idx = filePath.indexOf("testdata/");
		if (idx >= 0) {
			resourcePath = filePath.substring(idx);
		} else {
			idx = filePath.indexOf("config/");
			if (idx >= 0) {
				resourcePath = filePath.substring(idx);
			}
		}

		if (resourcePath == null) {
			resourcePath = new File(filePath).getName();
		}

		logger.info("Filesystem file not found, attempting classpath resource: " + resourcePath);
		InputStream is = TestDataProvider.class.getClassLoader().getResourceAsStream(resourcePath);
		if (is == null) {
			throw new IOException("Resource not found on classpath: " + resourcePath);
		}
		return objectMapper.readTree(is);
	}

	/**
	 * Generic loader that accepts explicit field order.
	 */
	public static Object[][] getTestData(String filePath, String dataNode, String[] fieldOrder) {
		try {
			logger.info("Loading test data from: " + filePath + " (fields: " + String.join(",", fieldOrder) + ")");
			JsonNode rootNode = loadJson(filePath);
			JsonNode dataArray = rootNode.get(dataNode);

			if (dataArray == null || !dataArray.isArray()) {
				logger.warn("No data node found or not an array: " + dataNode);
				return new Object[0][0];
			}

			List<Object[]> testData = new ArrayList<>();

			for (JsonNode dataItem : dataArray) {
				Object[] rowData = new Object[fieldOrder.length];
				for (int i = 0; i < fieldOrder.length; i++) {
					JsonNode valueNode = dataItem.get(fieldOrder[i]);
					rowData[i] = valueNode != null ? valueNode.asText() : "";
				}
				testData.add(rowData);
			}

			logger.info("Loaded " + testData.size() + " test data rows (ordered)");
			return testData.toArray(new Object[0][]);

		} catch (IOException e) {
			logger.error("Failed to load test data from: " + filePath, e);
			throw new RuntimeException("Test data loading failed", e);
		}
	}

	/**
	 * Backward-compatible loader that derives a deterministic field order from the first object.
	 */
	public static Object[][] getTestData(String filePath, String dataNode) {
		try {
			logger.info("Loading test data from: " + filePath);
			JsonNode rootNode = loadJson(filePath);
			JsonNode dataArray = rootNode.get(dataNode);

			if (dataArray == null || !dataArray.isArray() || dataArray.size() == 0) {
				logger.warn("No data found for node: " + dataNode);
				return new Object[0][0];
			}

			// Determine a stable order of fields from the first element
			JsonNode first = dataArray.get(0);
			List<String> fieldOrder = new ArrayList<>();
			for (Iterator<String> it = first.fieldNames(); it.hasNext();) {
				fieldOrder.add(it.next());
			}

			return getTestData(filePath, dataNode, fieldOrder.toArray(new String[0]));

		} catch (IOException e) {
			logger.error("Failed to load test data from: " + filePath, e);
			throw new RuntimeException("Test data loading failed", e);
		}
	}

}