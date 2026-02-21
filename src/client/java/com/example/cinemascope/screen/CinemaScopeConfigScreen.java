package com.example.cinemascope.screen;

import com.example.cinemascope.CinemaScopeClient;
import com.example.cinemascope.CinemaScopeConfig;
import com.example.cinemascope.CinemaScopeConfigManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class CinemaScopeConfigScreen extends Screen {

    private static final int ROW_HEIGHT = 24;

    private final Screen parent;

    private boolean enabled;
    private int toggleKeyCode;
    private double targetAspectRatio;
    private int barOpacityPercent;
    private boolean showInHudHidden;

    private boolean waitingForKey;

    private ButtonWidget enabledButton;
    private ButtonWidget keybindButton;
    private ButtonWidget showHudHiddenButton;
    private RatioSlider ratioSlider;
    private OpacitySlider opacitySlider;

    public CinemaScopeConfigScreen(Screen parent) {
        super(Text.literal("Cinema Scope Config"));
        this.parent = parent;

        CinemaScopeConfig config = CinemaScopeConfigManager.get();
        this.enabled = config.enabled;
        this.toggleKeyCode = config.toggleKeyCode;
        this.targetAspectRatio = config.targetAspectRatio;
        this.barOpacityPercent = config.barOpacityPercent;
        this.showInHudHidden = config.showInHudHidden;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 6;
        int widgetWidth = 260;
        int left = centerX - widgetWidth / 2;

        this.enabledButton = this.addDrawableChild(ButtonWidget.builder(Text.empty(), button -> {
            this.enabled = !this.enabled;
            refreshToggleTexts();
        }).dimensions(left, top, widgetWidth, 20).build());

        this.keybindButton = this.addDrawableChild(ButtonWidget.builder(Text.empty(), button -> {
            this.waitingForKey = true;
            refreshToggleTexts();
        }).dimensions(left, top + ROW_HEIGHT, widgetWidth, 20).build());

        this.ratioSlider = this.addDrawableChild(new RatioSlider(left, top + ROW_HEIGHT * 2, widgetWidth, 20, this.targetAspectRatio));
        this.opacitySlider = this.addDrawableChild(new OpacitySlider(left, top + ROW_HEIGHT * 3, widgetWidth, 20, this.barOpacityPercent));

        this.showHudHiddenButton = this.addDrawableChild(ButtonWidget.builder(Text.empty(), button -> {
            this.showInHudHidden = !this.showInHudHidden;
            refreshToggleTexts();
        }).dimensions(left, top + ROW_HEIGHT * 4, widgetWidth, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), button -> {
            closeWithoutSaving();
        }).dimensions(centerX - 196, this.height - 40, 128, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), button -> {
            resetToDefaults();
        }).dimensions(centerX - 64, this.height - 40, 128, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> {
            saveAndClose();
        }).dimensions(centerX + 68, this.height - 40, 128, 20).build());

        refreshToggleTexts();
    }

    @Override
    public void close() {
        closeWithoutSaving();
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (this.waitingForKey) {
            int keyCode = keyInput.getKeycode();
            this.toggleKeyCode = keyCode == GLFW.GLFW_KEY_ESCAPE
                ? InputUtil.UNKNOWN_KEY.getCode()
                : keyCode;
            this.waitingForKey = false;
            refreshToggleTexts();
            return true;
        }
        return super.keyPressed(keyInput);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        if (this.waitingForKey) {
            this.waitingForKey = false;
            refreshToggleTexts();
        }
        return super.mouseClicked(click, doubleClick);
    }

    private void closeWithoutSaving() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private void saveAndClose() {
        CinemaScopeConfig config = CinemaScopeConfigManager.get();
        config.enabled = this.enabled;
        config.toggleKeyCode = this.toggleKeyCode;
        config.targetAspectRatio = this.targetAspectRatio;
        config.barOpacityPercent = this.barOpacityPercent;
        config.showInHudHidden = this.showInHudHidden;
        config.sanitize();
        CinemaScopeConfigManager.save();
        CinemaScopeClient.applyKeybindFromConfig();
        closeWithoutSaving();
    }

    private void refreshToggleTexts() {
        this.enabledButton.setMessage(Text.literal("Enabled: " + (this.enabled ? "ON" : "OFF")));
        if (this.waitingForKey) {
            this.keybindButton.setMessage(Text.literal("Toggle Key: <press key, ESC = unbound>"));
        } else {
            String keyName = InputUtil.Type.KEYSYM.createFromCode(this.toggleKeyCode).getLocalizedText().getString();
            this.keybindButton.setMessage(Text.literal("Toggle Key: " + keyName));
        }
        this.showHudHiddenButton.setMessage(Text.literal("Show While HUD Hidden (F1): " + (this.showInHudHidden ? "ON" : "OFF")));
    }

    private void resetToDefaults() {
        CinemaScopeConfig defaults = new CinemaScopeConfig();
        defaults.sanitize();

        this.waitingForKey = false;
        this.enabled = defaults.enabled;
        this.toggleKeyCode = defaults.toggleKeyCode;
        this.targetAspectRatio = defaults.targetAspectRatio;
        this.barOpacityPercent = defaults.barOpacityPercent;
        this.showInHudHidden = defaults.showInHudHidden;

        this.ratioSlider.syncFromState();
        this.opacitySlider.syncFromState();
        refreshToggleTexts();
    }

    private final class RatioSlider extends SliderWidget {
        private RatioSlider(int x, int y, int width, int height, double current) {
            super(x, y, width, height, Text.empty(), (current - CinemaScopeConfig.MIN_ASPECT_RATIO)
                / (CinemaScopeConfig.MAX_ASPECT_RATIO - CinemaScopeConfig.MIN_ASPECT_RATIO));
            this.value = MathHelper.clamp(this.value, 0.0D, 1.0D);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(String.format("Target Aspect Ratio: %.2f:1", targetAspectRatio)));
        }

        @Override
        protected void applyValue() {
            double ratio = CinemaScopeConfig.MIN_ASPECT_RATIO
                + this.value * (CinemaScopeConfig.MAX_ASPECT_RATIO - CinemaScopeConfig.MIN_ASPECT_RATIO);
            targetAspectRatio = Math.round(ratio * 100.0D) / 100.0D;
            updateMessage();
        }

        private void syncFromState() {
            this.value = (targetAspectRatio - CinemaScopeConfig.MIN_ASPECT_RATIO)
                / (CinemaScopeConfig.MAX_ASPECT_RATIO - CinemaScopeConfig.MIN_ASPECT_RATIO);
            this.value = MathHelper.clamp(this.value, 0.0D, 1.0D);
            updateMessage();
        }
    }

    private final class OpacitySlider extends SliderWidget {
        private OpacitySlider(int x, int y, int width, int height, int currentPercent) {
            super(x, y, width, height, Text.empty(), MathHelper.clamp(currentPercent / 100.0D, 0.0D, 1.0D));
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Bar Opacity: " + barOpacityPercent + "%"));
        }

        @Override
        protected void applyValue() {
            barOpacityPercent = MathHelper.clamp((int) Math.round(this.value * 100.0D), 0, 100);
            updateMessage();
        }

        private void syncFromState() {
            this.value = MathHelper.clamp(barOpacityPercent / 100.0D, 0.0D, 1.0D);
            updateMessage();
        }
    }
}
