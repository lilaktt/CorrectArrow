//#if FORGE
package com.correctarrow.forge;

import com.correctarrow.CorrectArrow;
import com.correctarrow.network.Net;
import com.correctarrow.server.ServerHits;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(CorrectArrow.MOD_ID)
public final class CorrectArrowForge {
    public CorrectArrowForge() {
        Net.register();
        MinecraftForge.EVENT_BUS.addListener(CorrectArrowForge::onStartTracking);
        MinecraftForge.EVENT_BUS.addListener(CorrectArrowForge::onChangedDimension);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            com.correctarrow.client.ForgeClient.init();
        }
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
