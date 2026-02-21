package com.example.cinemascope;

import org.lwjgl.glfw.GLFW;

public final class CinemaScopeConfig {

    public static final int SCHEMA_VERSION = 1;
    public static final double MIN_ASPECT_RATIO = 1.60D;
    public static final double MAX_ASPECT_RATIO = 3.00D;

    public int schemaVersion = SCHEMA_VERSION;
    public boolean enabled = true;
    public int toggleKeyCode = GLFW.GLFW_KEY_K;
    public boolean runtimeVisible = true;
    public double targetAspectRatio = 2.39D;
    public int barOpacityPercent = 100;
    public boolean showInHudHidden = true;

    public void sanitize() {
        schemaVersion = SCHEMA_VERSION;
        targetAspectRatio = clamp(targetAspectRatio, MIN_ASPECT_RATIO, MAX_ASPECT_RATIO);
        barOpacityPercent = (int) clamp(barOpacityPercent, 0, 100);
    }

    public static int toAlphaChannel(int opacityPercent) {
        int clamped = (int) clamp(opacityPercent, 0, 100);
        return Math.round(clamped * 255.0F / 100.0F);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
