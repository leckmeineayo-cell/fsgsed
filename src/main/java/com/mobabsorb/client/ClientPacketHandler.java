package com.mobabsorb.client;

import com.mobabsorb.MorphState;
import com.mobabsorb.WingsState;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Обработка пакетов от сервера. Этот класс загружается только на клиенте. */
public final class ClientPacketHandler {

    private ClientPacketHandler() {
    }

    public static void onAbsorbed(List<String> ids, int total) {
        ClientState.absorbed = new ArrayList<>(ids);
        ClientState.total = total;
    }

    public static void onWings(UUID uuid, boolean active, boolean gliding) {
        if (active) {
            WingsState.ACTIVE.add(uuid);
        } else {
            WingsState.ACTIVE.remove(uuid);
        }
        if (gliding) {
            WingsState.GLIDING.add(uuid);
        } else {
            WingsState.GLIDING.remove(uuid);
        }
    }

    public static void onMorph(UUID uuid, String id) {
        if (id.isEmpty()) {
            MorphState.MORPHS.remove(uuid);
            MorphRenderer.forget(uuid);
        } else {
            MorphState.MORPHS.put(uuid, id);
        }

        Minecraft mc = Minecraft.getInstance();
        if (!id.isEmpty() && mc.player != null && mc.player.getUUID().equals(uuid)) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
    }
}
