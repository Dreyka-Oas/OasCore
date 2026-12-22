package oas.dreyka.oascore.config.sync.payload;

import java.util.Arrays;
import java.util.List;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.wire.WireCodec;
import oas.dreyka.oascore.config.sync.payload.wire.WireLists;

/** Packet with the answer of the server to an edit. */
public record EditResultPayload(String modId, String key, String currentText, String reason, List<String> arguments)
    implements OasPacket {
    private static final WireCodec<List<String>> TEXTS = WireLists.texts();
    public static final WireCodec<EditResultPayload> CODEC = WireCodec.of(
        (buffer, result) -> {
            buffer.writeUtf(result.modId).writeUtf(result.key).writeUtf(result.currentText).writeUtf(result.reason);
            TEXTS.encode(buffer, result.arguments);
        },
        buffer -> new EditResultPayload(buffer.readUtf(), buffer.readUtf(), buffer.readUtf(), buffer.readUtf(),
            TEXTS.decode(buffer)));
    public static final PacketKind<EditResultPayload> KIND =
        PacketKind.toClient("edit_result", EditResultPayload.class, CODEC);

    public EditResultPayload {
        arguments = List.copyOf(arguments);
    }

    public static EditResultPayload of(String modId, String key, EditOutcome outcome) {
        return new EditResultPayload(modId, key, outcome.currentText(),
            outcome.refusal().map(refusal -> refusal.reason().name()).orElse(""),
            outcome.refusal().map(Refusal::arguments).orElse(List.of()));
    }

    public EditOutcome outcome() {
        if (reason.isEmpty()) {
            return EditOutcome.accepted(currentText);
        }
        Refusal.Reason known = Arrays.stream(Refusal.Reason.values())
            .filter(candidate -> candidate.name().equals(reason))
            .findFirst()
            .orElse(Refusal.Reason.UNKNOWN_OPTION);
        return EditOutcome.refused(currentText, new Refusal(known, arguments));
    }

    @Override
    public PacketKind<EditResultPayload> kind() {
        return KIND;
    }
}
