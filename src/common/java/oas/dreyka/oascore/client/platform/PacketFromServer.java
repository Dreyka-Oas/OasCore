package oas.dreyka.oascore.client.platform;

import oas.dreyka.oascore.config.sync.payload.OasPacket;

/** Takes a packet the server sent, on the client thread. The connection tells one server from the next. */
@FunctionalInterface
public interface PacketFromServer {
    void receive(Object connection, OasPacket packet);
}
