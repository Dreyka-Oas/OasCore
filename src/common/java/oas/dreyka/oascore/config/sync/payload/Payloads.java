package oas.dreyka.oascore.config.sync.payload;

import java.util.List;

// Every packet of OasCore.
public final class Payloads {
    public static final int PROTOCOL = 1;
    public static final String NAMESPACE = "oascore";

    private Payloads() {
    }

    public static List<PacketKind<?>> all() {
        return List.of(RuleValuesPayload.KIND, RulesSchemaPayload.KIND, EditResultPayload.KIND,
            OpenScreenRequestPayload.KIND, EditRulePayload.KIND);
    }
}
