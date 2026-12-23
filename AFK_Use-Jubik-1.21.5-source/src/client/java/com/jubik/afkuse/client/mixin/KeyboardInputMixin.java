package com.jubik.afkuse.client.mixin;

import com.jubik.afkuse.afk.AfkManager;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void afk$tickMovement(CallbackInfo ci) {
        if (AfkManager.isAfkActive()) {
            AfkManager.MovementState state = AfkManager.getMovementState();

            boolean f = state.forward();
            boolean b = state.backward();
            boolean l = state.left();
            boolean r = state.right();
            boolean j = state.jump();

            ClientInput self = (ClientInput) (Object) this;

            // Override key presses
            self.keyPresses = new Input(
                f, b, l, r,
                j || self.keyPresses.jump(),
                self.keyPresses.shift(),
                self.keyPresses.sprint()
            );

            // Calculate impulses
            float forwardImpulse = (f == b) ? 0.0f : (f ? 1.0f : -1.0f);
            float leftImpulse = (l == r) ? 0.0f : (l ? 1.0f : -1.0f);

            ((ClientInputAccessor) self).setMoveVector(new Vec2(leftImpulse, forwardImpulse).normalized());
        }
    }
}
