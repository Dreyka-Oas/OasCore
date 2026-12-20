package oas.dreyka.oascore.config.sync.payload;

// One message of OasCore, without anything that belongs to a Minecraft version or a loader.
public interface OasPacket {
    PacketKind<?> kind();
}
