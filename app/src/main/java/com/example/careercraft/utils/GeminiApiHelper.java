
package com.example.careercraft.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Helper class for making OpenRouter API calls (OpenAI-compatible format)
 */
public class GeminiApiHelper {

    private static final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
        void onLoading();
    }

    public static void callGeminiAPI(Context context, String prompt, ApiCallback callback) {
        mainHandler.post(callback::onLoading);

        executorService.execute(() -> {
            HttpURLConnection conn = null;
            try {
                if (!ApiConfig.isApiKeyValid(context)) {
                    postError(callback, "API key not configured. Please check strings.xml");
                    return;
                }

                URL url = new URL(ApiConfig.getFullApiUrl());

                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("Authorization", "Bearer " + ApiConfig.getApiKey(context));
                conn.setDoOutput(true);
                conn.setDoInput(true);
                conn.setConnectTimeout(ApiConfig.CONNECT_TIMEOUT);
                conn.setReadTimeout(ApiConfig.READ_TIMEOUT);

                JSONObject requestBody = buildRequestBody(prompt);

                byte[] outputBytes = requestBody.toString().getBytes(StandardCharsets.UTF_8);
                OutputStream os = conn.getOutputStream();
                os.write(outputBytes);
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                String response = readResponse(conn, responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    String aiResponse = parseOpenRouterResponse(response);
                    postSuccess(callback, aiResponse);
                } else {
                    String errorMsg = parseErrorResponse(response, responseCode);
                    postError(callback, errorMsg);
                }

            } catch (Exception e) {
                e.printStackTrace();
                postError(callback, "Network error: " + e.getMessage());
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    private static JSONObject buildRequestBody(String prompt) throws Exception {
        JSONObject requestBody = new JSONObject();

        requestBody.put("model", ApiConfig.MODEL);

        JSONArray messages = new JSONArray();
        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        messages.put(userMessage);

        requestBody.put("messages", messages);
        requestBody.put("temperature", ApiConfig.TEMPERATURE);
        requestBody.put("max_tokens", ApiConfig.MAX_OUTPUT_TOKENS);

        return requestBody;
    }

    private static String readResponse(HttpURLConnection conn, int responseCode) throws Exception {
        BufferedReader reader;
        if (responseCode == HttpURLConnection.HTTP_OK) {
            reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        } else {
            reader = new BufferedReader(new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
        }

        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        return response.toString();
    }

    private static String parseOpenRouterResponse(String json) throws Exception {
        JSONObject root = new JSONObject(json);

        if (!root.has("choices")) {
            throw new Exception("No choices in response");
        }

        JSONArray choices = root.getJSONArray("choices");
        if (choices.length() == 0) {
            throw new Exception("Empty choices array");
        }

        JSONObject choice = choices.getJSONObject(0);

        if (choice.has("finish_reason")) {
            String finishReason = choice.getString("finish_reason");
            if (finishReason.equals("content_filter")) {
                throw new Exception("Response blocked by content filter");
            }
        }

        JSONObject message = choice.getJSONObject("message");
        String content = message.optString("content", "").trim();

        if (!content.isEmpty()) {
            return content;
        }

        throw new Exception("Unable to extract text from response");
    }

    private static String parseErrorResponse(String json, int responseCode) {
        try {
            JSONObject root = new JSONObject(json);
            if (root.has("error")) {
                JSONObject error = root.getJSONObject("error");
                String message = error.optString("message", "Unknown error");
                String code = error.optString("code", "");
                if (!code.isEmpty()) {
                    return "API Error (" + code + "): " + message;
                }
                return "API Error: " + message;
            }
        } catch (Exception e) {
            // Fall through
        }
        return "HTTP Error " + responseCode + ": " + getHttpErrorMessage(responseCode);
    }

    private static String getHttpErrorMessage(int code) {
        switch (code) {
            case 400: return "Bad request. Check API configuration.";
            case 401: return "Unauthorized. Check your API key.";
            case 402: return "Insufficient credits. Top up at openrouter.ai.";
            case 403: return "Forbidden. API key may be invalid or restricted.";
            case 404: return "Model not found. Check the model name in ApiConfig.";
            case 429: return "Too many requests. Please wait and try again.";
            case 500: return "Server error. Please try again later.";
            case 503: return "Service unavailable. Please try again later.";
            default:  return "Unknown error occurred.";
        }
    }

    private static void postSuccess(ApiCallback callback, String response) {
        mainHandler.post(() -> callback.onSuccess(response));
    }

    private static void postError(ApiCallback callback, String error) {
        mainHandler.post(() -> callback.onError(error));
    }
}