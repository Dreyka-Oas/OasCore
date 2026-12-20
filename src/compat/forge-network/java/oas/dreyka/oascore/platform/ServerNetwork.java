package oas.dreyka.oascore.platform;

import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import oas.dreyka.oascore.client.platform.PacketFromServer;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.PacketKind;
import oas.dreyka.oascore.config.sync.payload.Payloads;
import oas.dreyka.oascore.game.Names;

/** Packets on the server side, and the channel both sides share on Forge. Every loader has its own class of this name. */
public final class ServerNetwork {
    // Optional: a player without the mod can join, and one who has it can join any server.
    private static final SimpleChannel CHANNEL = ChannelBuilder.named(Names.of(Payloads.NAMESPACE + ":main"))
        .networkProtocolVersion(Payloads.PROTOCOL).optional().simpleChannel();

    private ServerNetwork() {
    }

    public static void register(PacketFromPlayer fromPlayer, PacketFromServer fromServer) {
        Payloads.all().forEach(kind -> add(kind, fromPlayer, fromServer));
        CHANNEL.build();
    }

    private static <T extends OasPacket> void add(PacketKind<T> kind, PacketFromPlayer fromPlayer, PacketFromServer fromServer) {
        CHANNEL.messageBuilder(kind.type(), kind.toClient() ? NetworkDirection.PLAY_TO_CLIENT : NetworkDirection.PLAY_TO_SERVER)
            .encoder((packet, buffer) -> kind.codec().encode(buffer, packet))
            .decoder(kind.codec()::decode)
            .consumerMainThread((packet, context) -> {
                if (kind.toClient()) {
                    fromServer.receive(context.getConnection(), packet);
                } else {
                    ServerPlayer player = context.getSender();
                    fromPlayer.receive(PlayerServer.of(player), player, packet);
                }
            })
            .add();
    }

    public static boolean canSend(ServerPlayer player, PacketKind<?> kind) {
        return hasMod(player.connection.getConnection());
    }

    public static void send(ServerPlayer player, OasPacket packet) {
        CHANNEL.send(packet, PacketDistributor.PLAYER.with(player));
    }

    public static boolean hasMod(Connection connection) {
        return CHANNEL.isRemotePresent(connection);
    }

    public static void sendToServer(OasPacket packet) {
        CHANNEL.send(packet, PacketDistributor.SERVER.noArg());
    }
}
