package oas.dreyka.oascore.platform;

import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import oas.dreyka.oascore.client.platform.PacketFromServer;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.PacketKind;
import oas.dreyka.oascore.config.sync.payload.Payloads;
import oas.dreyka.oascore.game.Names;

/** Packets on the server side, and the channel both sides share on Forge. Every loader has its own class of this name. */
public final class ServerNetwork {
    private static final String PROTOCOL = String.valueOf(Payloads.PROTOCOL);
    // Optional: a player without the mod can join, and one who has it can join any server.
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(Names.of(Payloads.NAMESPACE + ":main"),
        () -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

    private ServerNetwork() {
    }

    public static void register(PacketFromPlayer fromPlayer, PacketFromServer fromServer) {
        int index = 0;
        for (PacketKind<?> kind : Payloads.all()) {
            add(kind, index++, fromPlayer, fromServer);
        }
    }

    private static <T extends OasPacket> void add(PacketKind<T> kind, int index, PacketFromPlayer fromPlayer, PacketFromServer fromServer) {
        CHANNEL.messageBuilder(kind.type(), index, kind.toClient() ? NetworkDirection.PLAY_TO_CLIENT : NetworkDirection.PLAY_TO_SERVER)
            .encoder((packet, buffer) -> kind.codec().encode(buffer, packet))
            .decoder(kind.codec()::decode)
            .consumerMainThread((packet, context) -> {
                if (kind.toClient()) {
                    fromServer.receive(context.get().getNetworkManager(), packet);
                } else {
                    ServerPlayer player = context.get().getSender();
                    fromPlayer.receive(PlayerServer.of(player), player, packet);
                }
            })
            .add();
    }

    public static boolean canSend(ServerPlayer player, PacketKind<?> kind) {
        return hasMod(player.connection.connection);
    }

    public static void send(ServerPlayer player, OasPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static boolean hasMod(Connection connection) {
        return CHANNEL.isRemotePresent(connection);
    }

    public static void sendToServer(OasPacket packet) {
        CHANNEL.sendToServer(packet);
    }
}
