package oas.dreyka.oascore.config.sync.payload;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.resources.Identifier;

public final class Payloads {
    public static final int PROTOCOL = 1;
    static final int MAX_ENTRIES = 100_000;

    private Payloads() {
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(RuleValuesPayload.TYPE, RuleValuesPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RulesSchemaPayload.TYPE, RulesSchemaPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EditResultPayload.TYPE, EditResultPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenScreenRequestPayload.TYPE, OpenScreenRequestPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EditRulePayload.TYPE, EditRulePayload.CODEC);
    }

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("oascore", path + "_v" + PROTOCOL);
    }
}
