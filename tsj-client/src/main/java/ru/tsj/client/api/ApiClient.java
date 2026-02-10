package ru.tsj.client.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import com.fasterxml.jackson.databind.ObjectMapper;

import ru.tsj.client.Session;

public class ApiClient {

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper om = new ObjectMapper();

    private String authHeader() {
        String pair = Session.username + ":" + Session.password;
        String token = Base64.getEncoder().encodeToString(pair.getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }

    public void healthCheck() {
        String body = getRaw("/api/health", false);
        if (!body.contains("OK")) throw new RuntimeException("Health check failed: " + body);
    }

    public String getRaw(String path, boolean auth) {
        try {
            HttpRequest.Builder b = HttpRequest.newBuilder()
                    .uri(URI.create(Session.baseUrl + path))
                    .GET();
            if (auth) b.header("Authorization", authHeader());

            HttpResponse<String> resp = http.send(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() / 100 != 2) throw new ApiException(resp.statusCode(), resp.body());
            return resp.body();
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("GET failed: " + e.getMessage(), e);
        }
    }

    public <T> T get(String path, Class<T> clazz) {
        try {
            String json = getRaw(path, true);
            return om.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("GET parse failed: " + e.getMessage(), e);
        }
    }

    public <T> T post(String path, Object body, Class<T> clazz) {
        return sendWithBody("POST", path, body, clazz);
    }

    public <T> T put(String path, Object body, Class<T> clazz) {
        return sendWithBody("PUT", path, body, clazz);
    }

    public void delete(String path) {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(Session.baseUrl + path))
                    .header("Authorization", authHeader())
                    .DELETE()
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() / 100 != 2) throw new ApiException(resp.statusCode(), resp.body());
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("DELETE failed: " + e.getMessage(), e);
        }
    }

    private <T> T sendWithBody(String method, String path, Object body, Class<T> clazz) {
        try {
            String jsonBody = om.writeValueAsString(body);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(Session.baseUrl + path))
                    .header("Authorization", authHeader())
                    .header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() / 100 != 2) throw new ApiException(resp.statusCode(), resp.body());

            if (clazz == Void.class) return null;
            return om.readValue(resp.body(), clazz);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(method + " failed: " + e.getMessage(), e);
        }
    }

    public <T> T postNoBody(String path, Class<T> clazz) {
    try {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(Session.baseUrl + path))
                .header("Authorization", authHeader())
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() / 100 != 2) throw new ApiException(resp.statusCode(), resp.body());
        if (clazz == Void.class) return null;
        return om.readValue(resp.body(), clazz);
    } catch (ApiException e) {
        throw e;
    } catch (Exception e) {
        throw new RuntimeException("POST failed: " + e.getMessage(), e);
    }
}

}
