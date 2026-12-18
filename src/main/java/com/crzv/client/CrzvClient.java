package com.crzv.client;

import com.crzv.client.gui.CrzvScreen;
import com.crzv.client.module.BlockOverlay;
import com.crzv.client.module.Feature;
import com.crzv.client.module.Modules;
import com.crzv.client.util.Config;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class CrzvClient implements ClientModInitializer {
    public static KeyBinding OPEN;

    @Override
    public void onInitializeClient() {
        Modules.init();
        Config.load();

        OPEN = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crzv.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.crzv"));

        ClientTickEvents.END_CLIENT_TICK.register(CrzvClient::tick);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> Modules.BLOCK_OVERLAY.render(ctx));
        WorldRenderEvents.BLOCK_OUTLINE.register((ctx, outline) -> !BlockOverlay.hidesOutline());
        HudRenderCallback.EVENT.register((ctx, delta) -> Modules.HUD.render(ctx, delta));
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> Config.save());
    }

    private static void tick(MinecraftClient mc) {
        while (OPEN.wasPressed()) {
            if (mc.currentScreen == null && mc.world != null) mc.setScreen(new CrzvScreen());
        }
        long handle = mc.getWindow().getHandle();
        for (Feature m : Modules.ALL) {
            boolean down = mc.currentScreen == null && m.key != -1 && InputUtil.isKeyPressed(handle, m.key);
            if (m.key != -1 || m.keyWasDown) {
                m.onKey(down, m.keyWasDown);
                m.keyWasDown = down;
            }
            if (mc.player != null) m.onTick(mc);
        }
    }
}
