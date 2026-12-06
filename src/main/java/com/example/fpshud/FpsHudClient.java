package com.example.fpshud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class FpsHudClient implements ClientModInitializer {

    private static final int MARGIN = 6;
    private static final int PAD_X = 4;
    private static final int PAD_Y = 3;

    private static final int BG_COLOR = 0x80000000;
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    // Интервал обновления текста в наносекундах (500_000_000L = 0.5 секунды, 1_000_000_000L = 1 секунда)
    private static final long UPDATE_INTERVAL_NS = 500_000_000L;

    private static final int SAMPLE_SIZE = 64;
    private final long[] frameDeltas = new long[SAMPLE_SIZE];
    private int index = 0;
    private int filled = 0;
    private long lastNs = 0L;

    private long lastUpdateNs = 0L;
    private int cachedFps = 0;

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> render(drawContext));
    }

    private void render(DrawContext drawContext) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden) return;

        TextRenderer textRenderer = client.textRenderer;
        if (textRenderer == null) return;

        long now = System.nanoTime();
        if (lastNs != 0L) {
            long delta = now - lastNs;
            if (delta > 100_000L && delta < 500_000_000L) {
                frameDeltas[index] = delta;
                index = (index + 1) & (SAMPLE_SIZE - 1);
                if (filled < SAMPLE_SIZE) filled++;
            }
        }
        lastNs = now;

        // Обновляем цифру только раз в заданный интервал
        if (now - lastUpdateNs >= UPDATE_INTERVAL_NS) {
            cachedFps = computeMetrics();
            lastUpdateNs = now;
        }

        if (cachedFps <= 0) return;

        String text = "FPS: " + cachedFps;
        int textW = textRenderer.getWidth(text);
        int textH = textRenderer.fontHeight;

        drawContext.fill(MARGIN, MARGIN, MARGIN + textW + PAD_X * 2, MARGIN + textH + PAD_Y * 2, BG_COLOR);
        drawContext.drawText(textRenderer, text, MARGIN + PAD_X, MARGIN + PAD_Y, TEXT_COLOR, true);
    }

    private int computeMetrics() {
        if (filled == 0) return 0;
        long total = 0L;
        for (int i = 0; i < filled; i++) {
            long d = frameDeltas[i];
            int slot = i & 3;
            if (slot == 0) {
                total += (d >> 2);
            } else if ((slot & 1) == 1) {
                total += (d >> 1);
            } else {
                total += d;
            }
        }
        long avgNs = total / filled;
        return avgNs > 0L ? (int) (1_000_000_000L / avgNs) : 0;
    }
}