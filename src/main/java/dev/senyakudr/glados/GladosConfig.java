package dev.senyakudr.glados;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.*;

public final class GladosConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("glados-ai.json");
    public String openAiKey = "";
    public String fishKey = "";
    public String voiceId = "";
    public String model = "gpt-4o-mini";
    public boolean speakReplies = true;
    private static GladosConfig INSTANCE = new GladosConfig();
    public static GladosConfig get() { return INSTANCE; }
    public static void load() {
        try {
            if (Files.exists(FILE)) INSTANCE = GSON.fromJson(Files.readString(FILE), GladosConfig.class);
        } catch (Exception e) { System.err.println("[GLaDOS AI] Config read failed: " + e.getMessage()); }
        if (INSTANCE == null) INSTANCE = new GladosConfig();
    }
    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Path tmp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
            Files.writeString(tmp, GSON.toJson(this));
            try { Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (IOException ignored) { Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException e) { throw new RuntimeException("Could not save settings", e); }
    }
}