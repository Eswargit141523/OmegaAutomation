package com.omega.automation.utils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Lightweight HTTP checks (link health, redirects, security headers) independent of the browser. */
public final class HttpUtils {

    private static final String UA = "Mozilla/5.0 (OmegaAutomation HealthCheck)";

    private static final HttpClient FOLLOW = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(15)).build();

    private static final HttpClient NO_FOLLOW = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER)
            .connectTimeout(Duration.ofSeconds(15)).build();

    private HttpUtils() {
    }

    /** Final status code after redirects, or -1 when the request itself fails. */
    public static int status(String url) {
        try {
            int s = send(FOLLOW, url, "HEAD").statusCode();
            if (s == 400 || s == 403 || s == 405 || s == 501) {
                s = send(FOLLOW, url, "GET").statusCode();
            }
            return s;
        } catch (Exception e) {
            return -1;
        }
    }

    /** Status of the first response only (no redirect following). */
    public static HttpResponse<Void> noFollow(String url) throws Exception {
        return send(NO_FOLLOW, url, "GET");
    }

    public static HttpHeaders headers(String url) throws Exception {
        return send(FOLLOW, url, "GET").headers();
    }

    private static HttpResponse<Void> send(HttpClient client, String url, String method) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .method(method, HttpRequest.BodyPublishers.noBody())
                .header("User-Agent", UA)
                .timeout(Duration.ofSeconds(25)).build();
        return client.send(req, HttpResponse.BodyHandlers.discarding());
    }
}
