package com.mobabsorb.network;

import com.mobabsorb.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Клиент -> сервер: вырастить или убрать крылья. */
public final class WingsTogglePacket {

    public WingsTogglePacket() {
    }

    public static void encode(WingsTogglePacket msg, FriendlyByteBuf buf) {
    }

    public static WingsTogglePacket decode(FriendlyByteBuf buf) {
        return new WingsTogglePacket();
    }

    public static void handle(WingsTogglePacket msg, CustomPayloadEvent.Context ctx) {
        ServerPlayer sender = ctx.getSender();
        if (sender != null) {
            ServerLogic.onWingsToggle(sender);
        }
    }
}
