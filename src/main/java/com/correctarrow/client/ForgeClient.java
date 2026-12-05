//#if FORGE
package com.correctarrow.client;

import com.correctarrow.network.StuckArrowPayload;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
//#if MC >= 1.19
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
//#else
import net.minecraftforge.event.entity.EntityLeaveWorldEvent;
//#endif

public final class ForgeClient {
    private ForgeClient() {
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(ForgeClient::onLeaveLevel);
        MinecraftForge.EVENT_BUS.addListener(ForgeClient::onLoggingOut);
    }

    public static void accept(StuckArrowPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isSameThread()) {
            ClientArrows.accept(payload, mc);
        } else {
            mc.execute(() -> ClientArrows.accept(payload, mc));
        }
    }

    //#if MC >= 1.19
    private static void onLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            ClientArrows.forget(event.getEntity().getId());
        }
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientArrows.clear();
    }
    //#else
    private static void onLeaveLevel(EntityLeaveWorldEvent event) {
        if (event.getWorld().isClientSide()) {
            ClientArrows.forget(event.getEntity().getId());
        }
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        ClientArrows.clear();
    }
    //#endif
}
//#endif
