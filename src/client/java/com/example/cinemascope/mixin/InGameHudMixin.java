package com.example.cinemascope.mixin;

import com.example.cinemascope.CinemaScopeConfig;
import com.example.cinemascope.CinemaScopeConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws CinemaScope-style black bars behind the HUD.
 *
 * Requirements:
 * - World only (no title screen)
 * - F1 visibility can be toggled from config
 * - Shown during GUI screens (inventory/chat), but behind them
 */
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    private int cs_lastW = -1;
    private int cs_lastH = -1;
    private double cs_lastRatio = -1.0D;
    private int cs_barTop = 0;
    private int cs_barBottom = 0;
    private int cs_argb = 0xFF000000;

    @Inject(
        method = "method_1753",
        at = @At("HEAD"),
        remap = false
    )
    private void cinemascope$renderBars(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return; // world only

        CinemaScopeConfig config = CinemaScopeConfigManager.get();
        if (!config.enabled || !config.runtimeVisible) return;
        if (!config.showInHudHidden && client.options.hudHidden) return;

        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();
        int alpha = CinemaScopeConfig.toAlphaChannel(config.barOpacityPercent);
        cs_argb = (alpha << 24);

        if (w != cs_lastW || h != cs_lastH || config.targetAspectRatio != cs_lastRatio) {
            recalc(w, h, config.targetAspectRatio);
            cs_lastW = w;
            cs_lastH = h;
            cs_lastRatio = config.targetAspectRatio;
        }

        if (cs_barTop > 0) {
            context.fill(0, 0, w, cs_barTop, cs_argb);
        }
        if (cs_barBottom > 0) {
            context.fill(0, h - cs_barBottom, w, h, cs_argb);
        }
    }

    private void recalc(int w, int h, double targetRatio) {
        int effectiveH = (int) Math.floor(w / targetRatio);
        if (effectiveH >= h) {
            cs_barTop = 0;
            cs_barBottom = 0;
            return;
        }
        int total = h - effectiveH;
        cs_barTop = total / 2;           // remainder goes to bottom
        cs_barBottom = total - cs_barTop;
    }
}
