package com.jubik.afkuse.afk;

import com.jubik.afkuse.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.Random;

public class AfkManager {
    private static final Random RANDOM = new Random();

    private static boolean forward = false;
    private static boolean backward = false;
    private static boolean left = false;
    private static boolean right = false;
    private static boolean jump = false;

    private static int actionTicksRemaining = 0;
    private static int jumpTicksRemaining = 0;
    private static int ticksUntilNextJump = 20;
    private static float remainingTurnDegrees = 0.0f;
    private static String currentActionName = "Ожидание";

    public record MovementState(boolean forward, boolean backward, boolean left, boolean right, boolean jump) {}

    public static boolean isAfkActive() {
        return ModConfig.getInstance().isAfkEnabled();
    }

    public static void setAfkActive(boolean active) {
        ModConfig.getInstance().setAfkEnabled(active);
        if (!active) {
            resetMovement();
        }
    }

    public static void toggleAfk() {
        setAfkActive(!isAfkActive());
    }

    public static void resetMovement() {
        forward = false;
        backward = false;
        left = false;
        right = false;
        jump = false;
        actionTicksRemaining = 0;
        jumpTicksRemaining = 0;
        ticksUntilNextJump = 20;
        remainingTurnDegrees = 0.0f;
        currentActionName = "Ожидание";

        // Release jump key if it was pressed by bot
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.options != null && mc.options.keyJump != null) {
                mc.options.keyJump.setDown(false);
            }
            if (mc != null && mc.player != null) {
                mc.player.setJumping(false);
            }
        } catch (Exception ignored) {
        }
    }

    public static MovementState getMovementState() {
        if (!isAfkActive()) {
            return new MovementState(false, false, false, false, false);
        }
        return new MovementState(forward, backward, left, right, jump);
    }

    public static String getCurrentActionName() {
        if (!isAfkActive()) {
            return "Выключено";
        }
        StringBuilder sb = new StringBuilder(currentActionName);
        if (jump) {
            sb.append(" §b[Прыжок!]");
        }
        if (Math.abs(remainingTurnDegrees) > 1.0f) {
            sb.append(" §d[Поворот]");
        }
        return sb.toString();
    }

    public static void tick(Minecraft client) {
        if (!isAfkActive() || client.player == null) {
            if (actionTicksRemaining > 0 || forward || backward || left || right || jump) {
                resetMovement();
            }
            return;
        }

        LocalPlayer player = client.player;

        // Prevent pause on lost focus if configured
        if (ModConfig.getInstance().isDisablePauseOnLostFocus()) {
            if (client.options.pauseOnLostFocus) {
                client.options.pauseOnLostFocus = false;
            }
        }

        if (ModConfig.getInstance().isAfkTurnEnabled()) {
            if (Math.abs(remainingTurnDegrees) > 0.05f) {
                // Smooth rotation step: up to 3.5 degrees per tick (~70 deg/sec)
                float step = Math.signum(remainingTurnDegrees) * Math.min(3.5f, Math.abs(remainingTurnDegrees));
                player.turn(step / 0.15, 0.0);
                player.setYHeadRot(player.getYRot());
                player.setYBodyRot(player.getYRot());
                remainingTurnDegrees -= step;
            }
        }

        if (player.horizontalCollision) {
            // Player hit a wall or obstacle: force jump to step over blocks
            if (ModConfig.getInstance().isAfkJumpEnabled()) {
                jumpTicksRemaining = 4;
            }
            // Turn away from the obstacle (sharp turn: 80 to 140 degrees)
            if (ModConfig.getInstance().isAfkTurnEnabled() && Math.abs(remainingTurnDegrees) < 5.0f) {
                float turnAngle = (RANDOM.nextBoolean() ? 90.0f : -90.0f) + (RANDOM.nextFloat() * 40.0f - 20.0f);
                remainingTurnDegrees = turnAngle;
            }
            // Pick a new movement direction early
            if (actionTicksRemaining > 10) {
                actionTicksRemaining = 5;
            }
        }

        if (ModConfig.getInstance().isAfkJumpEnabled()) {
            ticksUntilNextJump--;

            // Periodic jump while moving
            boolean isMoving = forward || backward || left || right;
            if (ticksUntilNextJump <= 0) {
                if (isMoving && player.onGround()) {
                    jumpTicksRemaining = 4;
                    // Next jump in 20 to 50 ticks (1 to 2.5 seconds)
                    ticksUntilNextJump = 20 + RANDOM.nextInt(30);
                } else {
                    ticksUntilNextJump = 10;
                }
            }

            if (jumpTicksRemaining > 0) {
                jump = true;
                player.setJumping(true);
                if (client.options.keyJump != null) {
                    client.options.keyJump.setDown(true);
                }
                jumpTicksRemaining--;
            } else {
                jump = false;
                if (client.options.keyJump != null) {
                    client.options.keyJump.setDown(false);
                }
                player.setJumping(false);
            }
        } else {
            jump = false;
            jumpTicksRemaining = 0;
        }

        actionTicksRemaining--;

        if (actionTicksRemaining <= 0) {
            pickRandomAction(player);
        }
    }

    private static void pickRandomAction(LocalPlayer player) {
        // Actions:
        // 0-1: Forward (more common)
        // 2: Backward
        // 3: Left
        // 4: Right
        // 5: Forward + Left
        // 6: Forward + Right
        // 7: Backward + Left / Right
        // 8: Short Pause
        int choice = RANDOM.nextInt(9);
        actionTicksRemaining = 25 + RANDOM.nextInt(35); // 25 to 60 ticks (1.25s to 3s)

        forward = false;
        backward = false;
        left = false;
        right = false;

        switch (choice) {
            case 0, 1 -> {
                forward = true;
                currentActionName = "Вперёд";
            }
            case 2 -> {
                backward = true;
                currentActionName = "Назад";
            }
            case 3 -> {
                left = true;
                currentActionName = "Влево";
            }
            case 4 -> {
                right = true;
                currentActionName = "Вправо";
            }
            case 5 -> {
                forward = true;
                left = true;
                currentActionName = "Вперёд + Влево";
            }
            case 6 -> {
                forward = true;
                right = true;
                currentActionName = "Вперёд + Вправо";
            }
            case 7 -> {
                backward = true;
                if (RANDOM.nextBoolean()) {
                    left = true;
                    currentActionName = "Назад + Влево";
                } else {
                    right = true;
                    currentActionName = "Назад + Вправо";
                }
            }
            default -> {
                actionTicksRemaining = 12 + RANDOM.nextInt(15); // Short pause
                currentActionName = "Пауза";
            }
        }

        // Trigger an auto-turn when switching actions (60% chance)
        if (ModConfig.getInstance().isAfkTurnEnabled()) {
            if (RANDOM.nextInt(10) < 6) {
                // Turn between -60 and +60 degrees
                remainingTurnDegrees = (RANDOM.nextFloat() * 120.0f) - 60.0f;
            }
        }

        // Initial jump when starting forward move (30% chance)
        if (forward && ModConfig.getInstance().isAfkJumpEnabled() && player.onGround() && RANDOM.nextInt(3) == 0) {
            jumpTicksRemaining = 4;
        }
    }
}
