package oas.dreyka.oascore.platform;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.PacketKind;
import oas.dreyka.oascore.config.sync.payload.Payloads;
import oas.dreyka.oascore.game.Names;

/** An OasCore packet in the envelope Minecraft asks for since 1.20.5. The envelope adds no byte of its own. */
public record WrappedPacket(OasPacket packet) implements CustomPacketPayload {
    private static final Map<PacketKind<?>, Type<WrappedPacket>> TYPES = Payloads.all().stream()
        .collect(Collectors.toUnmodifiableMap(Function.identity(),
            kind -> new Type<>(Names.of(Payloads.NAMESPACE + ":" + kind.path()))));

    public static Type<WrappedPacket> typeOf(PacketKind<?> kind) {
        return TYPES.get(kind);
    }

    public static <T extends OasPacket> StreamCodec<FriendlyByteBuf, WrappedPacket> codec(PacketKind<T> kind) {
        return StreamCodec.of(
            (buffer, wrapped) -> kind.codec().encode(buffer, kind.type().cast(wrapped.packet())),
            buffer -> new WrappedPacket(kind.codec().decode(buffer)));
    }

    @Override
    public Type<WrappedPacket> type() {
        return typeOf(packet.kind());
    }
}
