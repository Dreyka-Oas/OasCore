package oas.dreyka.oascore.client.sync;

import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;

public interface SchemaReceiver {
    void acceptServerRules(RulesSchemaPayload payload);
}
