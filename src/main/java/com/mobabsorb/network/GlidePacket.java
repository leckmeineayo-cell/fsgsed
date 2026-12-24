package com.mobabsorb.network;

import com.mobabsorb.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Клиент -> сервер: игрок планирует на крыльях (true, шлётся регулярно) или приземлился (false). */
public final class GlidePacket {
    public final boolean gliding;

    public GlidePacket(boolean gliding) {
        this.gliding = gliding;
    }

    public static void encode(GlidePacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.gliding);
    }

    public static GlidePacket decode(FriendlyByteBuf buf) {
        return new GlidePacket(buf.readBoolean());
    }

    public static void handle(GlidePacket msg, CustomPayloadEvent.Context ctx) {
        ServerPlayer sender = ctx.getSender();
        if (sender != null) {
            ServerLogic.onGlide(sender, msg.gliding);
        }
    }
}
