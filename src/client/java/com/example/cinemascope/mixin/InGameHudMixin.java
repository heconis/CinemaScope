package com.example.cinemascope.mixin;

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
 * - Visible even when HUD is hidden (F1)
 * - Shown during GUI screens (inventory/chat), but behind them
 */
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    private static final double TARGET_RATIO = 2.39;

    private int cs_lastW = -1;
    private int cs_lastH = -1;
    private int cs_barTop = 0;
    private int cs_barBottom = 0;

    @Inject(
        method = "method_1753",
        at = @At("HEAD"),
        remap = false
    )
    private void cinemascope$renderBars(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return; // world only

        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();

        if (w != cs_lastW || h != cs_lastH) {
            recalc(w, h);
            cs_lastW = w;
            cs_lastH = h;
        }

        if (cs_barTop > 0) {
            context.fill(0, 0, w, cs_barTop, 0xFF000000);
        }
        if (cs_barBottom > 0) {
            context.fill(0, h - cs_barBottom, w, h, 0xFF000000);
        }
    }

    private void recalc(int w, int h) {
        int effectiveH = (int) Math.floor(w / TARGET_RATIO);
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
