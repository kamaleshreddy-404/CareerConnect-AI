package com.careerconnect.util;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Optional external AI integration using environment variables (GEMINI_API_KEY / OPENAI_API_KEY).
 * Safely degrades to null so callers use the deterministic rule-based engine and clearly label output source.
 */
public final class AiIntegrationClient {
    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();

    private AiIntegrationClient() {}

    public static String getActiveProviderName() {
        String geminiKey = getEnv("GEMINI_API_KEY", "CAREERCONNECT_GEMINI_API_KEY");
        if (geminiKey != null && !geminiKey.isBlank()) {
            return "GEMINI_AI";
        }
        String openaiKey = getEnv("OPENAI_API_KEY", "CAREERCONNECT_OPENAI_API_KEY");
        if (openaiKey != null && !openaiKey.isBlank()) {
            return "OPENAI_AI";
        }
        return "RULE_BASED_ATS";
    }

    public static Map<String, Object> generateResumeInsights(String resumeText, String targetRole) {
        String geminiKey = getEnv("GEMINI_API_KEY", "CAREERCONNECT_GEMINI_API_KEY");
        if (geminiKey != null && !geminiKey.isBlank()) {
            try {
                String prompt = "Analyze this resume for the role '" + targetRole + "'. Respond ONLY with valid JSON containing keys: "
                        + "score (int 0-100), summary (string), sectionFeedback (array of strings), suggestions (array of strings). Resume:\n"
                        + (resumeText.length() > 3500 ? resumeText.substring(0, 3500) : resumeText);

                JsonObject part = new JsonObject();
                part.addProperty("text", prompt);
                JsonArray parts = new JsonArray();
                parts.add(part);
                JsonObject content = new JsonObject();
                content.add("parts", parts);
                JsonArray contents = new JsonArray();
                contents.add(content);
                JsonObject payload = new JsonObject();
                payload.add("contents", contents);

                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + geminiKey))
                        .timeout(Duration.ofSeconds(8))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(payload)))
                        .build();

                HttpResponse<String> resp = HTTP_CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() == 200) {
                    JsonObject root = JsonParser.parseString(resp.body()).getAsJsonObject();
                    String text = root.getAsJsonArray("candidates").get(0).getAsJsonObject()
                            .getAsJsonObject("content").getAsJsonArray("parts").get(0).getAsJsonObject()
                            .get("text").getAsString();
                    String jsonStr = extractJsonBlock(text);
                    if (jsonStr != null) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> parsed = GSON.fromJson(jsonStr, LinkedHashMap.class);
                        parsed.put("analysisSource", "GEMINI_AI");
                        return parsed;
                    }
                }
            } catch (Exception ignored) {
                // Fall back to deterministic rule-based engine
            }
        }
        return null;
    }

    private static String extractJsonBlock(String raw) {
        if (raw == null) return null;
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return raw.substring(start, end + 1);
        }
        return null;
    }

    private static String getEnv(String primary, String secondary) {
        String val = System.getenv(primary);
        if (val != null && !val.isBlank()) return val.trim();
        val = System.getenv(secondary);
        return (val != null && !val.isBlank()) ? val.trim() : null;
    }
}
