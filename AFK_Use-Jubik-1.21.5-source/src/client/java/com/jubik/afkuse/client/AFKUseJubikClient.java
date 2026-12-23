package com.jubik.afkuse.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.jubik.afkuse.afk.AfkManager;
import com.jubik.afkuse.client.gui.AfkMenuScreen;
import com.jubik.afkuse.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class AFKUseJubikClient implements ClientModInitializer {
    public static KeyMapping OPEN_MENU_KEY;

    @Override
    public void onInitializeClient() {
        // Initialize and load configuration
        ModConfig.getInstance();

        // Register key binding for 'B' key
        OPEN_MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.afk_use_jubik.open_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "category.afk_use_jubik"
        ));

        // Register client tick event to listen for key presses and tick AFK logic
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_MENU_KEY.consumeClick()) {
                if (client.player != null) {
                    client.setScreen(new AfkMenuScreen());
                }
            }

            AfkManager.tick(client);
        });

        // Register HUD overlay when AFK is active
        HudRenderCallback.EVENT.register((guiGraphics, deltaTracker) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null && AfkManager.isAfkActive()) {
                String text = "§6[AFK_Use-Jubik] §aAFK: ВКЛ §7| §f" + AfkManager.getCurrentActionName() + " §7| §e[B - Меню]";
                int textW = mc.font.width(text);
                guiGraphics.fill(4, 4, textW + 8, 16, 0x88000000);
                guiGraphics.renderOutline(4, 4, textW + 4, 12, 0x5500FF00);
                guiGraphics.drawString(mc.font, text, 6, 6, 0xFFFFFF);
            }
        });
    }
}
