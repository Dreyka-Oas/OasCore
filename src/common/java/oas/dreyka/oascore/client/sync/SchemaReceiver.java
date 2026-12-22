package oas.dreyka.oascore.client.sync;

import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;

/** A screen that waits for the rules of the server. */
public interface SchemaReceiver {
    void acceptServerRules(RulesSchemaPayload payload);
}
