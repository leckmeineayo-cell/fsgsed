package com.mobabsorb.network;

import com.mobabsorb.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.UUID;

/** Сервер -> клиент: есть ли у игрока крылья и планирует ли он сейчас. */
public final class SyncWingsPacket {
    public final UUID player;
    public final boolean active;
    public final boolean gliding;

    public SyncWingsPacket(UUID player, boolean active, boolean gliding) {
        this.player = player;
        this.active = active;
        this.gliding = gliding;
    }

    public static void encode(SyncWingsPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.player);
        buf.writeBoolean(msg.active);
        buf.writeBoolean(msg.gliding);
    }

    public static SyncWingsPacket decode(FriendlyByteBuf buf) {
        UUID id = buf.readUUID();
        boolean active = buf.readBoolean();
        boolean gliding = buf.readBoolean();
        return new SyncWingsPacket(id, active, gliding);
    }

    public static void handle(SyncWingsPacket msg, CustomPayloadEvent.Context ctx) {
        ClientPacketHandler.onWings(msg.player, msg.active, msg.gliding);
    }
}
