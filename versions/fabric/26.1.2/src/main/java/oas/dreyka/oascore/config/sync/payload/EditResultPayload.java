package oas.dreyka.oascore.config.sync.payload;

import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.EditOutcome;

public record EditResultPayload(String modId, String key, String currentText, String reason, List<String> arguments)
    implements CustomPacketPayload {
    public static final Type<EditResultPayload> TYPE = new Type<>(Payloads.id("edit_result"));
    public static final StreamCodec<ByteBuf, EditResultPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, EditResultPayload::modId,
        ByteBufCodecs.STRING_UTF8, EditResultPayload::key,
        ByteBufCodecs.STRING_UTF8, EditResultPayload::currentText,
        ByteBufCodecs.STRING_UTF8, EditResultPayload::reason,
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(Payloads.MAX_ENTRIES)), EditResultPayload::arguments,
        EditResultPayload::new);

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
    public Type<EditResultPayload> type() {
        return TYPE;
    }
}
