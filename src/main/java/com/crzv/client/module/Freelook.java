package com.crzv.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class Freelook extends Feature {
    public final Setting mode = add(Setting.mode("Mode", 0, "Hold", "Toggle"));
    public final Setting third = add(Setting.bool("Third Person", true));

    public boolean active;
    public float yaw, pitch;
    private Perspective previous;

    public Freelook() {
        super("Freelook", "Look around without turning");
        enabled = true;
        key = GLFW.GLFW_KEY_LEFT_ALT;
    }

    @Override
    public void onKey(boolean down, boolean wasDown) {
        if (!enabled) return;
        if (mode.getIndex() == 0) setActive(down);
        else if (down && !wasDown) setActive(!active);
    }

    @Override
    public void onDisable() {
        setActive(false);
    }

    private void setActive(boolean a) {
        if (a == active) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (a) {
            if (mc.player == null) return;
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
            previous = mc.options.getPerspective();
            if (third.getBool()) mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            active = true;
        } else {
            active = false;
            if (third.getBool() && previous != null) mc.options.setPerspective(previous);
        }
    }

    public void rotate(double dx, double dy) {
        yaw += (float) (dx * 0.15);
        pitch = MathHelper.clamp(pitch + (float) (dy * 0.15), -90f, 90f);
    }
}
