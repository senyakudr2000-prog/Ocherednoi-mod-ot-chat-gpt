package dev.senyakudr.glados;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class GladosScreen extends Screen {
    private TextFieldWidget openAi, fish, voice, prompt;
    private String status = "Enter your API keys and save.";
    public GladosScreen() { super(Text.literal("GLaDOS AI")); }
    @Override protected void init() {
        int x = (width - 300) / 2, y = 42;
        GladosConfig c = GladosConfig.get();
        openAi = new TextFieldWidget(textRenderer, x, y, 300, 20, Text.literal("OpenAI API key"));
        openAi.setMaxLength(512); openAi.setText(c.openAiKey); openAi.setPlaceholder(Text.literal("OpenAI API key")); addDrawableChild(openAi);
        fish = new TextFieldWidget(textRenderer, x, y + 44, 300, 20, Text.literal("Fish Audio API key"));
        fish.setMaxLength(512); fish.setText(c.fishKey); fish.setPlaceholder(Text.literal("Fish Audio API key")); addDrawableChild(fish);
        voice = new TextFieldWidget(textRenderer, x, y + 88, 300, 20, Text.literal("Fish Audio voice ID"));
        voice.setMaxLength(128); voice.setText(c.voiceId); voice.setPlaceholder(Text.literal("Voice model ID")); addDrawableChild(voice);
        prompt = new TextFieldWidget(textRenderer, x, y + 132, 300, 20, Text.literal("Message"));
        prompt.setMaxLength(500); prompt.setPlaceholder(Text.literal("Type a message to GLaDOS")); addDrawableChild(prompt);
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            c.openAiKey = openAi.getText().trim(); c.fishKey = fish.getText().trim(); c.voiceId = voice.getText().trim();
            c.save(); status = "Settings saved locally.";
        }).dimensions(x, y + 164, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Send"), b -> send()).dimensions(x + 155, y + 164, 145, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close()).dimensions(x, y + 192, 300, 20).build());
    }
    private void send() {
        String message = prompt.getText().trim();
        if (message.isEmpty()) return;
        GladosConfig c = GladosConfig.get();
        if (c.openAiKey.isBlank()) { status = "Add your OpenAI API key first."; return; }
        status = "Thinking…";
        GladosClientService.ask(message, answer -> {
            status = answer;
            if (c.speakReplies && !c.fishKey.isBlank()) GladosSpeech.speak(answer);
        }, error -> status = "Error: " + error);
        prompt.setText("");
    }
    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
        ctx.drawTextWrapped(textRenderer, "OpenAI = AI. Fish Audio = voice. Press O to open this menu.", (width - 300) / 2, 30, 300, 0xAAAAAA);
        ctx.drawTextWrapped(textRenderer, status, (width - 300) / 2, height - 52, 300, 0xFFFFFF);
        super.render(ctx, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }
}