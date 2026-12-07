package io.github.netrinn.fpshud;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class FpsHudClient implements ClientModInitializer {
    private static final int MARGIN = 6;
    private static final int PADDING_X = 4;
    private static final int PADDING_Y = 3;
    private static final int BG_COLOR = 0x80000000;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final long UPDATE_INTERVAL_MS = 500L;

    private double minMultiplier = 2.0;
    private double maxMultiplier = 3.0;

    private long lastUpdateMs = 0L;
    private int displayedFps = 0;

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> renderHud(drawContext));
        registerCommands();
    }

    private void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("gfhud")
                .then(ClientCommandManager.argument("min", DoubleArgumentType.doubleArg(0.1, 100.0))
                    .then(ClientCommandManager.argument("max", DoubleArgumentType.doubleArg(0.1, 100.0))
                        .executes(context -> {
                            double min = DoubleArgumentType.getDouble(context, "min");
                            double max = DoubleArgumentType.getDouble(context, "max");

                            if (min > max) {
                                context.getSource().sendError(Text.literal("Min multiplier cannot be greater than max."));
                                return 0;
                            }

                            minMultiplier = min;
                            maxMultiplier = max;
                            lastUpdateMs = 0L;

                            context.getSource().sendFeedback(
                                Text.literal(String.format("FPS multiplier set to %.2fx - %.2fx", min, max))
                            );
                            return 1;
                        })
                    )
                )
            )
        );
    }

    private void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden || client.textRenderer == null) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastUpdateMs >= UPDATE_INTERVAL_MS) {
            double multiplier = (minMultiplier == maxMultiplier)
                ? minMultiplier
                : ThreadLocalRandom.current().nextDouble(minMultiplier, maxMultiplier);

            displayedFps = (int) Math.round(client.getCurrentFps() * multiplier);
            lastUpdateMs = now;
        }

        if (displayedFps <= 0) {
            return;
        }

        String label = "FPS: " + displayedFps;
        int width = client.textRenderer.getWidth(label);
        int height = client.textRenderer.fontHeight;

        context.fill(MARGIN, MARGIN, MARGIN + width + PADDING_X * 2, MARGIN + height + PADDING_Y * 2, BG_COLOR);
        context.drawText(client.textRenderer, label, MARGIN + PADDING_X, MARGIN + PADDING_Y, TEXT_COLOR, true);
    }
}
