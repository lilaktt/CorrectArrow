//#if NEOFORGE
package com.correctarrow.client;

import com.correctarrow.CorrectArrow;
import com.correctarrow.network.StuckArrowPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

@Mod(value = CorrectArrow.MOD_ID, dist = Dist.CLIENT)
public final class NeoForgeClient {
    public NeoForgeClient(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(NeoForgeClient::onLeaveLevel);
        NeoForge.EVENT_BUS.addListener(NeoForgeClient::onLoggingOut);
    }

    public static void accept(StuckArrowPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isSameThread()) {
            ClientArrows.accept(payload, mc);
        } else {
            mc.execute(() -> ClientArrows.accept(payload, mc));
        }
    }

    private static void onLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            ClientArrows.forget(event.getEntity().getId());
        }
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientArrows.clear();
    }
}
//#endif
