package com.mobabsorb.client;

import com.mobabsorb.MobAbsorb;
import com.mobabsorb.WingsState;
import com.mobabsorb.network.GlidePacket;
import com.mobabsorb.network.Network;
import com.mobabsorb.network.WingsTogglePacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/**
 * Крылья на стороне клиента. Планирование сделано как у элитр (то же состояние "полёта с элитрами"),
 * но без самих элитр. Первые 13 секунд есть тяга (можно держать высоту), потом остаётся только планирование.
 */
final class WingsClient {

    static final KeyMapping WINGS_KEY = new KeyMapping(
            "key.mobabsorb.wings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.mobabsorb");

    private static final float MAX_ENERGY = MobAbsorb.WING_FLIGHT_TICKS;

    static volatile boolean gliding;
    static float energy = MAX_ENERGY;
    static int glideTicks;

    private static boolean wasJump;
    private static int sendTimer;

    private WingsClient() {
    }

    static void reset() {
        gliding = false;
        energy = MAX_ENERGY;
        glideTicks = 0;
        wasJump = false;
        WingsState.ACTIVE.clear();
        WingsState.GLIDING.clear();
    }

    static void tick(Minecraft mc, LocalPlayer player, boolean cheats) {
        while (WINGS_KEY.consumeClick()) {
            if (mc.screen == null) {
                Network.sendToServer(new WingsTogglePacket());
            }
        }

        boolean active = cheats && ClientState.total >= MobAbsorb.WINGS_UNLOCK
                && WingsState.ACTIVE.contains(player.getUUID());
        boolean jump = mc.options.keyJump.isDown() && mc.screen == null;
        boolean pressed = jump && !wasJump;
        wasJump = jump;

        if (gliding) {
            glideTicks++;
            boolean stop = !active || player.onGround() || player.isInWater() || player.isInLava()
                    || player.isPassenger() || player.getAbilities().flying || player.isSpectator();
            if (stop) {
                endGlide(player);
                return;
            }
            player.startFallFlying();
            if (energy > 0.0F) {
                energy -= 1.0F;
                // Тяга: плавно разгоняемся в ту сторону, куда смотрим
                Vec3 look = player.getLookAngle();
                Vec3 dm = player.getDeltaMovement();
                Vec3 target = look.scale(1.1D);
                player.setDeltaMovement(dm.add(target.subtract(dm).scale(0.08D)));
            }
            if (++sendTimer >= 10) {
                sendTimer = 0;
                Network.sendToServer(new GlidePacket(true));
            }
            return;
        }

        if (energy < MAX_ENERGY) {
            energy = Math.min(MAX_ENERGY, energy + 0.5F);
        }

        if (active && pressed && !player.onGround() && !player.isInWater() && !player.isInLava()
                && !player.isPassenger() && !player.getAbilities().mayfly && !player.getAbilities().flying
                && !player.isFallFlying() && !player.isSpectator()) {
            if (energy >= 20.0F) {
                gliding = true;
                glideTicks = 0;
                sendTimer = 0;
                player.startFallFlying();
                Network.sendToServer(new GlidePacket(true));
            } else {
                player.displayClientMessage(Component.literal("Крылья отдыхают"), true);
            }
        }
    }

    private static void endGlide(LocalPlayer player) {
        gliding = false;
        glideTicks = 0;
        player.stopFallFlying();
        Network.sendToServer(new GlidePacket(false));
    }

    static void renderHud(GuiGraphics g, Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || !WingsState.ACTIVE.contains(player.getUUID())) {
            return;
        }
        if (!gliding && energy >= MAX_ENERGY) {
            return;
        }
        int w = 60;
        int x = g.guiWidth() / 2 - w / 2;
        int y = g.guiHeight() / 2 + 32;
        float fraction = Math.min(1.0F, energy / MAX_ENERGY);
        g.fill(x - 1, y - 1, x + w + 1, y + 4, 0xFF000000);
        g.fill(x, y, x + (int) (w * fraction), y + 3, 0xFF55CCFF);
    }
}
