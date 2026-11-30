package com.neuskyblock.data.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public final class HttpUtil {
    private static final String USER_AGENT = "NeuProfileViewer/1.0 (Minecraft 26.2 Fabric)";

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private HttpUtil() {}

    public static String encodePath(String segment) {
        return URLEncoder.encode(segment, StandardCharsets.UTF_8).replace("+", "%20");
    }

    public static JsonObject getJson(String url) throws ApiException {
        return getJson(url, null);
    }

    public static JsonObject getJson(String url, String apiKey) throws ApiException {
        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(12))
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .GET();

        if (apiKey != null && !apiKey.isBlank()) {
            reqBuilder.header("API-Key", apiKey.trim());
        }

        try {
            HttpResponse<String> response = CLIENT.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int code = response.statusCode();
            String body = response.body() == null ? "" : response.body().trim();

            if (code == 403 && apiKey != null && !apiKey.isBlank()) {
                throw new ApiException(code, "Invalid or expired Hypixel API key. Update it with /pvkey <key>");
            }
            if (code == 404) {
                throw new ApiException(code, "Player not found or has no SkyBlock profiles.");
            }
            if (code == 429) {
                throw new ApiException(code, "API rate limit reached (HTTP 429). Please retry in a moment.");
            }
            if (code == 403 || body.startsWith("<!DOCTYPE html") || body.startsWith("<html")) {
                throw new ApiException(code, "API blocked by Cloudflare / proxy (HTTP " + code + ").");
            }
            if (code < 200 || code >= 300) {
                throw new ApiException(code, "API returned HTTP " + code);
            }
            if (body.isEmpty()) {
                throw new ApiException(code, "Empty API response.");
            }

            JsonElement parsed = JsonParser.parseString(body);
            if (!parsed.isJsonObject()) {
                throw new ApiException(code, "Unexpected JSON payload (not an object).");
            }
            return parsed.getAsJsonObject();
        } catch (ApiException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "Request interrupted.");
        } catch (IOException e) {
            throw new ApiException(0, "Network error: " + e.getMessage());
        } catch (Exception e) {
            throw new ApiException(0, "JSON parse error: " + e.getMessage());
        }
    }

    public static final class ApiException extends Exception {
        public final int statusCode;

        public ApiException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }
    }
}
