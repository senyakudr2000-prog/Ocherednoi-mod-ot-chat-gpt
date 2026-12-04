package dev.senyakudr.glados;

import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.io.*;
import javax.sound.sampled.*;

public final class GladosSpeech {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
    private GladosSpeech() {}
    public static void speak(String text) {
        Thread worker = new Thread(() -> {
            try {
                GladosConfig c = GladosConfig.get();
                JsonObject body = new JsonObject();
                body.addProperty("text", text);
                if (!c.voiceId.isBlank()) body.addProperty("reference_id", c.voiceId);
                HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.fish.audio/v1/tts"))
                    .timeout(Duration.ofSeconds(90)).header("Authorization", "Bearer " + c.fishKey)
                    .header("Content-Type", "application/json").header("model", "s2.1-pro-free")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
                HttpResponse<byte[]> response = HTTP.send(request, HttpResponse.BodyHandlers.ofByteArray());
                if (response.statusCode() / 100 != 2) throw new IOException("Fish Audio HTTP " + response.statusCode());
                try (AudioInputStream audio = AudioSystem.getAudioInputStream(new ByteArrayInputStream(response.body()))) {
                    Clip clip = AudioSystem.getClip(); clip.open(audio); clip.start();
                }
            } catch (Exception e) { System.err.println("[GLaDOS AI] Speech failed: " + e.getMessage()); }
        }, "glados-speech");
        worker.setDaemon(true); worker.start();
    }
}