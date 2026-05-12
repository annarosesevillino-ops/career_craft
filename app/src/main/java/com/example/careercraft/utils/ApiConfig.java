package com.example.careercraft.utils;

import android.content.Context;

import com.example.careercraft.BuildConfig;

public class ApiConfig {

    // 🔗 OpenRouter Chat Completions Endpoint
    public static final String OPENROUTER_API_URL =
            "https://openrouter.ai/api/v1/chat/completions";

    // 🔑 API Key from local.properties via BuildConfig
    private static final String OPENROUTER_API_KEY =
            BuildConfig.OPENROUTER_API_KEY;

    // ⏱️ Network Timeout Settings (in milliseconds)
    public static final int CONNECT_TIMEOUT = 30000;
    public static final int READ_TIMEOUT = 30000;

    // 🎛️ Generation Configuration
    public static final double TEMPERATURE = 0.7;
    public static final int MAX_OUTPUT_TOKENS = 2048;

    // 🤖 Model
    public static final String MODEL =
            "nvidia/nemotron-3-super-120b-a12b:free";

    public static String getApiKey(Context context) {
        return OPENROUTER_API_KEY;
    }

    public static boolean isApiKeyValid(Context context) {
        return OPENROUTER_API_KEY != null
                && !OPENROUTER_API_KEY.isEmpty();
    }

    public static String getFullApiUrl() {
        return OPENROUTER_API_URL;
    }
}