package com.example.ai;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class AIClient {
    private final OkHttpClient client;
    private final AIConfig config;
    private final Gson gson;
    
    public AIClient() {
        this.config = AIConfig.getInstance();
        this.client = new OkHttpClient.Builder()
                .connectTimeout(config.getTimeout(), java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(config.getTimeout(), java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(config.getTimeout(), java.util.concurrent.TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }
    
    public String chat(String prompt) throws IOException {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", config.getModel());
        
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        
        requestBody.put("messages", new Object[]{message});
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 2000);
        
        RequestBody body = RequestBody.create(
                gson.toJson(requestBody),
                MediaType.parse("application/json")
        );
        
        Request request = new Request.Builder()
                .url(config.getBaseUrl() + "/chat/completions")
                .header("Authorization", "Bearer " + config.getApiKey())
                .header("Content-Type", "application/json")
                .post(body)
                .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("AI API request failed: " + response.code());
            }
            
            String responseBody = response.body().string();
            JsonObject json = gson.fromJson(responseBody, JsonObject.class);
            
            return json.getAsJsonArray("choices")
                    .get(0)
                    .getAsJsonObject()
                    .get("message")
                    .getAsJsonObject()
                    .get("content")
                    .getAsString();
        }
    }
}