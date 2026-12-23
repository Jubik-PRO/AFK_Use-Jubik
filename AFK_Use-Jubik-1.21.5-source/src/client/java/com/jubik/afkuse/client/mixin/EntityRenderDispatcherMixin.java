package com.jubik.afkuse.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.jubik.afkuse.config.ModConfig;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.HitboxRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.Color;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    @Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
    private static void afk$renderCustomColoredHitbox(
            PoseStack poseStack,
            VertexConsumer vertexConsumer,
            HitboxRenderState hitboxRenderState,
            CallbackInfo ci
    ) {
        ModConfig config = ModConfig.getInstance();
        if (config.isCustomHitboxColor()) {
            ci.cancel();
            poseStack.pushPose();
            poseStack.translate(hitboxRenderState.offsetX(), hitboxRenderState.offsetY(), hitboxRenderState.offsetZ());

            float r, g, b, a;
            if (config.isRainbowHitbox()) {
                long time = System.currentTimeMillis();
                float hue = (time % 4000L) / 4000.0f;
                int rgb = Color.HSBtoRGB(hue, 0.85f, 1.0f);
                r = ((rgb >> 16) & 0xFF) / 255.0f;
                g = ((rgb >> 8) & 0xFF) / 255.0f;
                b = (rgb & 0xFF) / 255.0f;
                a = config.getHitboxAlpha();
            } else {
                r = config.getHitboxRed();
                g = config.getHitboxGreen();
                b = config.getHitboxBlue();
                a = config.getHitboxAlpha();
            }

            ShapeRenderer.renderLineBox(
                poseStack,
                vertexConsumer,
                hitboxRenderState.x0(),
                hitboxRenderState.y0(),
                hitboxRenderState.z0(),
                hitboxRenderState.x1(),
                hitboxRenderState.y1(),
                hitboxRenderState.z1(),
                r, g, b, a
            );

            poseStack.popPose();
        }
    }

    @Inject(method = "shouldRenderHitBoxes", at = @At("HEAD"), cancellable = true)
    private void afk$forceShowHitBoxes(CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.getInstance().isForceShowHitboxes()) {
            cir.setReturnValue(true);
        }
    }
}
