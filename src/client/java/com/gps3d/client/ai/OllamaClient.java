package com.gps3d.client.ai;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class OllamaClient {

    private static final String MODEL =
        "qwen2.5:0.5b";

    private static final String ENDPOINT =
        "http://127.0.0.1:11434/api/generate";

    private final HttpClient client =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    public CompletableFuture<String> ask(String prompt) {

        JsonObject body = new JsonObject();

        body.addProperty("model", MODEL);
        body.addProperty("prompt", prompt);
        body.addProperty("stream", false);
        body.addProperty("keep_alive", "0");

        JsonObject options = new JsonObject();

        options.addProperty("temperature", 0.1);
        options.addProperty("num_ctx", 512);
        options.addProperty("num_predict", 32);
        options.addProperty("num_thread", 2);

        body.add("options", options);

        HttpRequest request =
            HttpRequest.newBuilder()
                .uri(URI.create(ENDPOINT))
                .timeout(Duration.ofSeconds(90))
                .header(
                    "Content-Type",
                    "application/json"
                )
                .POST(
                    HttpRequest.BodyPublishers
                        .ofString(body.toString())
                )
                .build();

        return client.sendAsync(
            request,
            HttpResponse.BodyHandlers.ofString()
        ).thenApply(response -> {

            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                    "Ollama HTTP " +
                    response.statusCode()
                );
            }

            JsonObject json =
                JsonParser.parseString(
                    response.body()
                ).getAsJsonObject();

            if (!json.has("response")) {
                throw new IllegalStateException(
                    "Respuesta invalida"
                );
            }

            return json.get("response")
                .getAsString()
                .strip();
        });
    }
}
