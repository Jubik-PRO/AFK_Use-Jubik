package com.jubik.afkuse.client.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class ColorSlider extends AbstractSliderButton {
    private final String label;
    private final boolean isPercentage;
    private final Consumer<Float> onValueChange;

    public ColorSlider(int x, int y, int width, int height, String label, float initialValue, boolean isPercentage, Consumer<Float> onValueChange) {
        super(x, y, width, height, Component.empty(), initialValue);
        this.label = label;
        this.isPercentage = isPercentage;
        this.onValueChange = onValueChange;
        this.updateMessage();
    }

    @Override
    protected void updateMessage() {
        if (isPercentage) {
            int pct = (int) Math.round(this.value * 100.0);
            this.setMessage(Component.literal(label + ": " + pct + "%"));
        } else {
            int byteVal = (int) Math.round(this.value * 255.0);
            this.setMessage(Component.literal(label + ": " + byteVal));
        }
    }

    @Override
    protected void applyValue() {
        if (this.onValueChange != null) {
            this.onValueChange.accept((float) this.value);
        }
    }

    public void setSliderValue(float val) {
        this.value = Math.clamp((double) val, 0.0, 1.0);
        this.updateMessage();
    }
}
