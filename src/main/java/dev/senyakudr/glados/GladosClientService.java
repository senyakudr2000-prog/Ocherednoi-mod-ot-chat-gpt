package dev.senyakudr.glados;

import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.concurrent.*;
import java.util.function.Consumer;

public final class GladosClientService {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
    private static final ExecutorService WORKERS = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "glados-api"); t.setDaemon(true); return t;
    });
    private GladosClientService() {}
    public static void ask(String prompt, Consumer<String> success, Consumer<String> failure) {
        WORKERS.submit(() -> {
            try {
                GladosConfig c = GladosConfig.get();
                JsonObject body = new JsonObject();
                body.addProperty("model", c.model);
                JsonArray messages = new JsonArray();
                JsonObject system = new JsonObject();
                system.addProperty("role", "system");
                system.addProperty("content", "You are GLaDOS, a dry, witty, composed AI companion in Minecraft. Reply in Russian unless the player uses another language. Do not claim to change the game or inventory; this version only chats.");
                messages.add(system);
                JsonObject user = new JsonObject();
                user.addProperty("role", "user"); user.addProperty("content", prompt); messages.add(user);
                body.add("messages", messages);
                HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.openai.com/v1/chat/completions"))
                    .timeout(Duration.ofSeconds(60)).header("Authorization", "Bearer " + c.openAiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
                HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() / 100 != 2) throw new IllegalStateException("OpenAI HTTP " + response.statusCode());
                String answer = JsonParser.parseString(response.body()).getAsJsonObject()
                    .getAsJsonArray("choices").get(0).getAsJsonObject()
                    .getAsJsonObject("message").get("content").getAsString();
                success.accept(answer);
            } catch (Exception e) {
                failure.accept(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
            }
        });
    }
}