package com.example.ai;

public class AIConfig {
    private static final AIConfig instance = new AIConfig();
    
    private final String apiKey = "sk-KPqKzhRy31H1cAT7zrkV9JsX1qaEqvMppsFJUK0wKQZkZqD4";
    private final String baseUrl = "https://apihub.agnes-ai.com/v1";
    private final String model = "agnes-2.0-flash";
    private final int timeout = 30;
    
    private AIConfig() {}
    
    public static AIConfig getInstance() {
        return instance;
    }
    
    public String getApiKey() {
        return apiKey;
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
    
    public String getModel() {
        return model;
    }
    
    public int getTimeout() {
        return timeout;
    }
}