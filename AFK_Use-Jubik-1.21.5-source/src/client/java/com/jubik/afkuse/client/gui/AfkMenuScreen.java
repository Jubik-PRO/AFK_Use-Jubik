package com.jubik.afkuse.client.gui;

import com.jubik.afkuse.afk.AfkManager;
import com.jubik.afkuse.client.AFKUseJubikClient;
import com.jubik.afkuse.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AfkMenuScreen extends Screen {
    private Button afkToggleButton;
    private Button afkJumpButton;
    private Button afkTurnButton;
    private Button afkPauseButton;

    private Button hitboxToggleButton;
    private Button customColorButton;
    private Button rainbowButton;

    private ColorSlider redSlider;
    private ColorSlider greenSlider;
    private ColorSlider blueSlider;
    private ColorSlider alphaSlider;

    public AfkMenuScreen() {
        super(Component.literal("AFK_Use-Jubik Menu"));
    }

    @Override
    protected void init() {
        super.init();

        ModConfig config = ModConfig.getInstance();
        int centerX = this.width / 2;

        int leftX = centerX - 190;
        int rightX = centerX + 10;
        int colWidth = 180;
        int btnHeight = 20;

        int leftY = 46;

        // AFK ON/OFF Toggle Button (Prominent)
        afkToggleButton = Button.builder(getAfkToggleText(), btn -> {
            AfkManager.toggleAfk();
            btn.setMessage(getAfkToggleText());
        }).bounds(leftX, leftY, colWidth, btnHeight)
          .tooltip(Tooltip.create(Component.literal("Включить или выключить автоматическое случайное движение персонажа")))
          .build();
        addRenderableWidget(afkToggleButton);

        leftY += 25;

        // AFK Jump Toggle
        afkJumpButton = Button.builder(getAfkJumpText(), btn -> {
            config.setAfkJumpEnabled(!config.isAfkJumpEnabled());
            btn.setMessage(getAfkJumpText());
        }).bounds(leftX, leftY, colWidth, btnHeight)
          .tooltip(Tooltip.create(Component.literal("Случайные прыжки и преодоление блоков при столкновении")))
          .build();
        addRenderableWidget(afkJumpButton);

        leftY += 25;

        // AFK Roam Turn Toggle
        afkTurnButton = Button.builder(getAfkTurnText(), btn -> {
            config.setAfkTurnEnabled(!config.isAfkTurnEnabled());
            btn.setMessage(getAfkTurnText());
        }).bounds(leftX, leftY, colWidth, btnHeight)
          .tooltip(Tooltip.create(Component.literal("Плавное изменение угла взгляда для естественного перемещения и защиты от застреваний")))
          .build();
        addRenderableWidget(afkTurnButton);

        leftY += 25;

        // AFK No Pause on Lost Focus Toggle
        afkPauseButton = Button.builder(getAfkPauseText(), btn -> {
            config.setDisablePauseOnLostFocus(!config.isDisablePauseOnLostFocus());
            btn.setMessage(getAfkPauseText());
            if (this.minecraft != null && config.isDisablePauseOnLostFocus()) {
                this.minecraft.options.pauseOnLostFocus = false;
            }
        }).bounds(leftX, leftY, colWidth, btnHeight)
          .tooltip(Tooltip.create(Component.literal("Не ставить игру на паузу при сворачивании окна или потере фокуса")))
          .build();
        addRenderableWidget(afkPauseButton);

        int rightY = 46;

        // Hitbox visibility button
        hitboxToggleButton = Button.builder(getHitboxToggleText(), btn -> {
            boolean newState = !config.isForceShowHitboxes();
            config.setForceShowHitboxes(newState);
            if (this.minecraft != null && this.minecraft.getEntityRenderDispatcher() != null) {
                this.minecraft.getEntityRenderDispatcher().setRenderHitBoxes(newState);
            }
            btn.setMessage(getHitboxToggleText());
        }).bounds(rightX, rightY, colWidth, btnHeight)
          .tooltip(Tooltip.create(Component.literal("Отображение хитбоксов существ (аналог F3 + B)")))
          .build();
        addRenderableWidget(hitboxToggleButton);

        rightY += 24;

        // Custom Color Toggle
        customColorButton = Button.builder(getCustomColorText(), btn -> {
            config.setCustomHitboxColor(!config.isCustomHitboxColor());
            btn.setMessage(getCustomColorText());
        }).bounds(rightX, rightY, colWidth / 2 - 2, btnHeight)
          .tooltip(Tooltip.create(Component.literal("Включить или выключить замену стандартного цвета хитбоксов")))
          .build();
        addRenderableWidget(customColorButton);

        // Rainbow Mode Toggle
        rainbowButton = Button.builder(getRainbowText(), btn -> {
            config.setRainbowHitbox(!config.isRainbowHitbox());
            btn.setMessage(getRainbowText());
        }).bounds(rightX + colWidth / 2 + 2, rightY, colWidth / 2 - 2, btnHeight)
          .tooltip(Tooltip.create(Component.literal("Динамическая плавная переливающаяся радужная подсветка хитбоксов")))
          .build();
        addRenderableWidget(rainbowButton);

        rightY += 24;

        // Red Slider
        redSlider = new ColorSlider(rightX, rightY, colWidth, 18, "Красный (R)", config.getHitboxRed(), false, val -> {
            config.setHitboxRed(val);
        });
        addRenderableWidget(redSlider);

        rightY += 21;

        // Green Slider
        greenSlider = new ColorSlider(rightX, rightY, colWidth, 18, "Зелёный (G)", config.getHitboxGreen(), false, val -> {
            config.setHitboxGreen(val);
        });
        addRenderableWidget(greenSlider);

        rightY += 21;

        // Blue Slider
        blueSlider = new ColorSlider(rightX, rightY, colWidth, 18, "Синий (B)", config.getHitboxBlue(), false, val -> {
            config.setHitboxBlue(val);
        });
        addRenderableWidget(blueSlider);

        rightY += 21;

        // Alpha Slider
        alphaSlider = new ColorSlider(rightX, rightY, colWidth, 18, "Яркость / Alpha", config.getHitboxAlpha(), true, val -> {
            config.setHitboxAlpha(val);
        });
        addRenderableWidget(alphaSlider);

        rightY += 22;

        // Color Presets Row
        int presetBtnW = 28;
        int presetBtnH = 16;
        int presetSpacing = 2;
        int presetStartX = rightX;

        // Preset White
        addRenderableWidget(Button.builder(Component.literal("§fБел"), btn -> applyPreset(1.0f, 1.0f, 1.0f))
            .bounds(presetStartX, rightY, presetBtnW, presetBtnH)
            .tooltip(Tooltip.create(Component.literal("Белый (Стандартный)")))
            .build());

        // Preset Red
        addRenderableWidget(Button.builder(Component.literal("§cКрс"), btn -> applyPreset(1.0f, 0.1f, 0.1f))
            .bounds(presetStartX + (presetBtnW + presetSpacing), rightY, presetBtnW, presetBtnH)
            .tooltip(Tooltip.create(Component.literal("Красный")))
            .build());

        // Preset Green
        addRenderableWidget(Button.builder(Component.literal("§aЗел"), btn -> applyPreset(0.1f, 1.0f, 0.1f))
            .bounds(presetStartX + (presetBtnW + presetSpacing) * 2, rightY, presetBtnW, presetBtnH)
            .tooltip(Tooltip.create(Component.literal("Зелёный")))
            .build());

        // Preset Blue
        addRenderableWidget(Button.builder(Component.literal("§9Син"), btn -> applyPreset(0.1f, 0.5f, 1.0f))
            .bounds(presetStartX + (presetBtnW + presetSpacing) * 3, rightY, presetBtnW, presetBtnH)
            .tooltip(Tooltip.create(Component.literal("Синий")))
            .build());

        // Preset Yellow
        addRenderableWidget(Button.builder(Component.literal("§eЖёл"), btn -> applyPreset(1.0f, 1.0f, 0.1f))
            .bounds(presetStartX + (presetBtnW + presetSpacing) * 4, rightY, presetBtnW, presetBtnH)
            .tooltip(Tooltip.create(Component.literal("Жёлтый")))
            .build());

        // Preset Purple
        addRenderableWidget(Button.builder(Component.literal("§dФил"), btn -> applyPreset(0.8f, 0.2f, 1.0f))
            .bounds(presetStartX + (presetBtnW + presetSpacing) * 5, rightY, presetBtnW, presetBtnH)
            .tooltip(Tooltip.create(Component.literal("Фиолетовый")))
            .build());

        int bottomY = Math.max(leftY + 30, rightY + 25);
        addRenderableWidget(Button.builder(Component.literal("§aГотово / Закрыть §7[B / ESC]"), btn -> {
            this.onClose();
        }).bounds(centerX - 100, bottomY, 200, 22).build());
    }

    private void applyPreset(float r, float g, float b) {
        ModConfig config = ModConfig.getInstance();
        config.setColor(r, g, b, config.getHitboxAlpha());
        config.setRainbowHitbox(false);
        rainbowButton.setMessage(getRainbowText());
        redSlider.setSliderValue(r);
        greenSlider.setSliderValue(g);
        blueSlider.setSliderValue(b);
    }

    private Component getAfkToggleText() {
        return AfkManager.isAfkActive()
            ? Component.literal("AFK Режим: §a§l[ВКЛЮЧЁН]")
            : Component.literal("AFK Режим: §c§l[ВЫКЛЮЧЕН]");
    }

    private Component getAfkJumpText() {
        return ModConfig.getInstance().isAfkJumpEnabled()
            ? Component.literal("Прыжки: §aВКЛ")
            : Component.literal("Прыжки: §cВЫКЛ");
    }

    private Component getAfkTurnText() {
        return ModConfig.getInstance().isAfkTurnEnabled()
            ? Component.literal("Авто-поворот: §aВКЛ")
            : Component.literal("Авто-поворот: §cВЫКЛ");
    }

    private Component getAfkPauseText() {
        return ModConfig.getInstance().isDisablePauseOnLostFocus()
            ? Component.literal("Фон без паузы: §aВКЛ")
            : Component.literal("Фон без паузы: §cВЫКЛ");
    }

    private Component getHitboxToggleText() {
        boolean showing = ModConfig.getInstance().isForceShowHitboxes()
            || (Minecraft.getInstance().getEntityRenderDispatcher() != null && Minecraft.getInstance().getEntityRenderDispatcher().shouldRenderHitBoxes());
        return showing
            ? Component.literal("Хитбоксы: §a§l[ВИДИМЫ]")
            : Component.literal("Хитбоксы: §7§l[СКРЫТЫ]");
    }

    private Component getCustomColorText() {
        return ModConfig.getInstance().isCustomHitboxColor()
            ? Component.literal("Цвет: §aВКЛ")
            : Component.literal("Цвет: §cВЫКЛ");
    }

    private Component getRainbowText() {
        return ModConfig.getInstance().isRainbowHitbox()
            ? Component.literal("Радуга: §dВКЛ")
            : Component.literal("Радуга: §7ВЫКЛ");
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (AFKUseJubikClient.OPEN_MENU_KEY.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int leftX = centerX - 190;
        int rightX = centerX + 10;
        int colWidth = 180;

        // Title Header
        guiGraphics.drawCenteredString(this.font, "§6§l★ AFK_Use-Jubik ★", centerX, 12, 0xFFFFFF);
        guiGraphics.drawCenteredString(this.font, "§7Меню настроек мода • Minecraft 1.21.5 • Java 21", centerX, 23, 0xAAAAAA);

        // Section Headers
        guiGraphics.drawString(this.font, "§e§l1. AFK Передвижение", leftX, 35, 0xFFFF55);
        guiGraphics.drawString(this.font, "§e§l2. Настройка хитбоксов", rightX, 35, 0xFFFF55);

        // Left Panel: AFK Live Status Card
        int statusCardY = 150;
        int statusCardH = 42;
        guiGraphics.fill(leftX, statusCardY, leftX + colWidth, statusCardY + statusCardH, 0x66000000);
        guiGraphics.renderOutline(leftX, statusCardY, colWidth, statusCardH, 0x55AAAAAA);

        guiGraphics.drawString(this.font, "§fСтатус бота:", leftX + 6, statusCardY + 6, 0xFFFFFF);
        if (AfkManager.isAfkActive()) {
            guiGraphics.drawString(this.font, "§a● Активен §7(ходиит рандомно)", leftX + 6, statusCardY + 17, 0x55FF55);
            guiGraphics.drawString(this.font, "§7Действие: §e" + AfkManager.getCurrentActionName(), leftX + 6, statusCardY + 28, 0xFFFF55);
        } else {
            guiGraphics.drawString(this.font, "§c○ Остановлен", leftX + 6, statusCardY + 17, 0xFF5555);
            guiGraphics.drawString(this.font, "§7Нажмите кнопку выше для включения", leftX + 6, statusCardY + 28, 0x888888);
        }

        // Right Panel: Hitbox Color Swatch Preview
        ModConfig config = ModConfig.getInstance();
        int previewX = rightX + colWidth - 45;
        int previewY = 32;
        int previewW = 45;
        int previewH = 12;

        int r, g, b, a;
        if (config.isRainbowHitbox()) {
            long time = System.currentTimeMillis();
            float hue = (time % 4000L) / 4000.0f;
            int rgb = java.awt.Color.HSBtoRGB(hue, 0.9f, 1.0f);
            r = (rgb >> 16) & 0xFF;
            g = (rgb >> 8) & 0xFF;
            b = rgb & 0xFF;
            a = (int)(config.getHitboxAlpha() * 255);
        } else {
            r = (int)(config.getHitboxRed() * 255);
            g = (int)(config.getHitboxGreen() * 255);
            b = (int)(config.getHitboxBlue() * 255);
            a = (int)(config.getHitboxAlpha() * 255);
        }
        int argb = (a << 24) | (r << 16) | (g << 8) | b;
        guiGraphics.fill(previewX, previewY, previewX + previewW, previewY + previewH, argb);
        guiGraphics.renderOutline(previewX, previewY, previewW, previewH, 0xFFFFFFFF);
    }
}
