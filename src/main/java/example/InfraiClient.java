package example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class InfraiClient {
    private static final String BASE_URL = "https://api.infrai.cc/v1";
    private final String key;
    private final HttpClient http = HttpClient.newHttpClient();

    public InfraiClient(String key) {
        this.key = key;
    }

    public String get(String path) throws IOException, InterruptedException {
        String requestPath = path.startsWith("/v1/") ? path.substring(3) : path;
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + requestPath))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + key)
                    .header("Accept", "application/json")
                    .method("GET", HttpRequest.BodyPublishers.noBody())
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String body = response.body();
            if (body.contains("\"ok\":false")) {
                throw new IOException("Infrai request rejected: " + body);
            }
            if (response.statusCode() == 429 && attempt < 2) {
                Thread.sleep((long) Math.pow(2, attempt) * 500);
                continue;
            }
            if (response.statusCode() >= 500) {
                throw new IOException("Infrai transport response: " + response.statusCode());
            }
            return body;
        }
        throw new IOException("Infrai request could not be completed");
    }
}
