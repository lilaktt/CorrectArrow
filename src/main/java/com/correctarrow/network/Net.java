package com.correctarrow.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Collection;
//#if FABRIC
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//#if MC >= 1.20.5
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//#else
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
//#endif
//#elseif NEOFORGE
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerLevel;
//#else
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
//#endif

public final class Net {
    private Net() {
    }

    //#if FABRIC
    public static void register() {
        //#if MC >= 26.1
        PayloadTypeRegistry.clientboundPlay().register(StuckArrowPayload.TYPE, StuckArrowPayload.CODEC);
        //#elseif MC >= 1.20.5
        PayloadTypeRegistry.playS2C().register(StuckArrowPayload.TYPE, StuckArrowPayload.CODEC);
        //#endif
    }

    public static Collection<ServerPlayer> trackers(Entity entity) {
        return PlayerLookup.tracking(entity);
    }

    public static void send(ServerPlayer player, StuckArrowPayload payload) {
        //#if MC >= 1.20.5
        if (ServerPlayNetworking.canSend(player, StuckArrowPayload.TYPE)) {
            ServerPlayNetworking.send(player, payload);
        }
        //#else
        if (ServerPlayNetworking.canSend(player, StuckArrowPayload.ID)) {
            FriendlyByteBuf buf = PacketByteBufs.create();
            payload.write(buf);
            ServerPlayNetworking.send(player, StuckArrowPayload.ID, buf);
        }
        //#endif
    }
    //#elseif NEOFORGE
    public static Collection<ServerPlayer> trackers(Entity entity) {
        ServerLevel level = (ServerLevel) entity.level();
        return level.getChunkSource().chunkMap.getPlayers(entity.chunkPosition(), false).stream()
                .filter(player -> player != entity)
                .toList();
    }

    public static void send(ServerPlayer player, StuckArrowPayload payload) {
        if (player.connection.hasChannel(StuckArrowPayload.TYPE)) {
            player.connection.send(new ClientboundCustomPayloadPacket(payload));
        }
    }
    //#else
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder.named(StuckArrowPayload.ID)
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(version -> true)
            .serverAcceptedVersions(version -> true)
            .simpleChannel();

    public static void register() {
        CHANNEL.messageBuilder(StuckArrowPayload.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(StuckArrowPayload::write)
                .decoder(StuckArrowPayload::read)
                //#if MC >= 1.19
                .consumerMainThread((payload, context) -> com.correctarrow.client.ForgeClient.accept(payload))
                //#else
                .consumer((payload, context) -> {
                    com.correctarrow.client.ForgeClient.accept(payload);
                    context.get().setPacketHandled(true);
                })
                //#endif
                .add();
    }

    public static Collection<ServerPlayer> trackers(Entity entity) {
        ServerLevel level = (ServerLevel) entity.level();
        return level.getChunkSource().chunkMap.getPlayers(entity.chunkPosition(), false).stream()
                .filter(player -> player != entity)
                .toList();
    }

    public static void send(ServerPlayer player, StuckArrowPayload payload) {
        if (CHANNEL.isRemotePresent(player.connection.connection)) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
        }
    }
    //#endif
}
