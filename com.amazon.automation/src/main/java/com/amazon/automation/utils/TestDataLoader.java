package com.amazon.automation.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class TestDataLoader {
    private static final Map<String, String> data = new HashMap<>();
    private static boolean initialized = false;

    private static void init() {
        if (initialized) return;
        initialized = true;
        ObjectMapper mapper = new ObjectMapper();
        try {
            String projectDir = System.getProperty("user.dir");
            String[] baseDirs = {
                    projectDir + "/src/test/resources/testdata/",
                    projectDir + "/src/test/resources/",
                    projectDir + "/target/test-classes/testdata/",
                    projectDir + "/target/test-classes/"
            };
            String[] candidates = {"testdata.json", "testData.json", "test_data.json"};
            File foundFile = null;
            for (String base : baseDirs) {
                for (String c : candidates) {
                    System.out.println("[TestDataLoader] checking " + base + c);
                    File tmp = new File(base + c);
                    if (tmp.exists()) {
                        foundFile = tmp;
                        break;
                    }
                }
                if (foundFile != null) break;
            }
            if (foundFile == null) {
                // try classpath resource as fallback (surefire/test classpath)
                for (String c : candidates) {
                    String resourcePath1 = "testdata/" + c;
                    String resourcePath2 = c; // root of classpath
                    InputStream is = TestDataLoader.class.getClassLoader().getResourceAsStream(resourcePath1);
                    if (is != null) {
                        System.out.println("[TestDataLoader] found classpath resource: " + resourcePath1);
                        JsonNode root = mapper.readTree(is);
                        populateDataFromJson(root);
                        System.out.println("[TestDataLoader] loaded keys: " + data.keySet());
                        return;
                    }
                    is = TestDataLoader.class.getClassLoader().getResourceAsStream(resourcePath2);
                    if (is != null) {
                        System.out.println("[TestDataLoader] found classpath resource: " + resourcePath2);
                        JsonNode root = mapper.readTree(is);
                        populateDataFromJson(root);
                        System.out.println("[TestDataLoader] loaded keys: " + data.keySet());
                        return;
                    }
                }
                System.out.println("[TestDataLoader] no test data file found in file system and no classpath resource found");
                return;
            }
            System.out.println("[TestDataLoader] using test data file: " + foundFile.getAbsolutePath());
            JsonNode root = mapper.readTree(foundFile);
            populateDataFromJson(root);
            System.out.println("[TestDataLoader] loaded keys: " + data.keySet());

        } catch (IOException e) {
            System.out.println("[TestDataLoader] error reading test data: " + e.getMessage());
            // ignore - data map will stay empty
        }
    }

    private static void populateDataFromJson(JsonNode root) {
        if (root == null || !root.isObject()) return;
        Iterator<Map.Entry<String, JsonNode>> fields = root.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            JsonNode node = entry.getValue();
            if (node.isValueNode()) {
                data.put(entry.getKey(), node.asText());
            }
        }
        // Map common nested structures
        if (root.has("loginCredentials") && root.get("loginCredentials").isArray()
                && root.get("loginCredentials").size() > 0) {
            JsonNode cred = root.get("loginCredentials").get(0);
            if (cred.has("username")) data.put("email", cred.get("username").asText());
            if (cred.has("username")) data.put("username", cred.get("username").asText());
            if (cred.has("password")) data.put("password", cred.get("password").asText());
        }
        if (root.has("searchTerms") && root.get("searchTerms").isArray()
                && root.get("searchTerms").size() > 0) {
            JsonNode s = root.get("searchTerms").get(0);
            if (s.has("keyword")) data.put("searchProduct", s.get("keyword").asText());
            if (s.has("productName")) data.put("ProductName", s.get("productName").asText());
        }
        // Also populate lowercase variants for convenience
        Map<String, String> lowerCopy = new HashMap<>();
        for (Map.Entry<String, String> e : data.entrySet()) {
            lowerCopy.put(e.getKey().toLowerCase(), e.getValue());
        }
        data.putAll(lowerCopy);
    }

    public static String get(String key) {
        init();
        if (key == null) return null;
        String v = data.get(key);
        if (v == null) v = data.get(key.toLowerCase());
        System.out.println("[TestDataLoader] get('" + key + "') -> '" + v + "'");
        return v;
    }
}