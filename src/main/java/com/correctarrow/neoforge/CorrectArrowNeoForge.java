//#if NEOFORGE
package com.correctarrow.neoforge;

import com.correctarrow.CorrectArrow;
import com.correctarrow.network.StuckArrowPayload;
import com.correctarrow.server.ServerHits;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(CorrectArrow.MOD_ID)
public final class CorrectArrowNeoForge {
    public CorrectArrowNeoForge(IEventBus modBus) {
        modBus.addListener(CorrectArrowNeoForge::registerPayloads);
        NeoForge.EVENT_BUS.addListener(CorrectArrowNeoForge::onStartTracking);
        NeoForge.EVENT_BUS.addListener(CorrectArrowNeoForge::onChangedDimension);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(StuckArrowPayload.TYPE, StuckArrowPayload.CODEC,
                (payload, context) -> com.correctarrow.client.NeoForgeClient.accept(payload));
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerHits.sync(event.getTarget(), player);
        }
    }

    private static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerHits.sync(player, player);
        }
    }
}
//#endif
