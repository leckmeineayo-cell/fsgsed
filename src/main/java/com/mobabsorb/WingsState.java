package com.mobabsorb;

import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Общее состояние крыльев: у кого они выращены и кто сейчас планирует. */
@Mod.EventBusSubscriber(modid = MobAbsorb.MODID)
public final class WingsState {

    public static final Set<UUID> ACTIVE = ConcurrentHashMap.newKeySet();
    public static final Set<UUID> GLIDING = ConcurrentHashMap.newKeySet();

    private WingsState() {
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ACTIVE.clear();
        GLIDING.clear();
    }
}
