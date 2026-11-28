package com.hitmusic;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class MotionClient implements ClientModInitializer {
    public static KeyBinding openKey;
    private static boolean pendingOpen = false;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("hitmusic", "main"));
        openKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.hitmusic.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, category));

        // Di Android (layar sentuh) pakai command: /motion  (buka GUI) dan /motion stop (hentikan mining)
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("motion")
                    .executes(ctx -> {
                        pendingOpen = true;
                        return 1;
                    })
                    .then(ClientCommandManager.literal("stop").executes(ctx -> {
                        MinecraftClient mc = MinecraftClient.getInstance();
                        if (AutoMine.running) AutoMine.stop(mc, "Mining dihentikan");
                        return 1;
                    })));
            dispatcher.register(ClientCommandManager.literal("hitmusic").executes(ctx -> {
                pendingOpen = true;
                return 1;
            }));
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                pendingOpen = true;
            }
            if (pendingOpen && client.currentScreen == null && client.player != null) {
                pendingOpen = false;
                client.setScreen(new MotionScreen());
            }
            Audio.tick(client);
            AutoMine.tick(client);
        });

        // gerak kamera halus AutoMine dihitung tiap frame
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> AutoMine.frame(MinecraftClient.getInstance()));
    }
}
