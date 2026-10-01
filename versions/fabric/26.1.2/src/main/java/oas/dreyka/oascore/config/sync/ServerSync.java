package oas.dreyka.oascore.config.sync;

import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import oas.dreyka.oascore.config.sync.payload.OpenScreenRequestPayload;
import oas.dreyka.oascore.config.sync.payload.Payloads;
import oas.dreyka.oascore.config.watch.ServerExecutor;

public final class ServerSync {
    private ServerSync() {
    }

    public static void register(ConfigRegistry registry, ModTexts texts) {
        Payloads.register();
        AtomicReference<MinecraftServer> running = new AtomicReference<>();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> useServerThread(registry,
            new ServerExecutor(server, () -> !server.isRunning() || server.isStopped()), server.isDedicatedServer()));
        ServerLifecycleEvents.SERVER_STARTED.register(running::set);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            running.set(null);
            dropServerThread(registry, server.isDedicatedServer());
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            RuleBroadcast.sendEverything(handler.player, registry);
            OpsNotice.onJoin(server, handler.player, registry, texts);
        });
        ServerPlayNetworking.registerGlobalReceiver(OpenScreenRequestPayload.TYPE, (payload, context) ->
            context.responseSender().sendPacket(RuleEdits.schemaFor(context.server(), context.player(), registry, texts)));
        ServerPlayNetworking.registerGlobalReceiver(EditRulePayload.TYPE, (payload, context) ->
            context.responseSender().sendPacket(RuleEdits.handle(context.server(), context.player(), payload, registry)));
        registry.events().onRulesChanged(settings -> {
            MinecraftServer server = running.get();
            if (server != null) {
                RuleBroadcast.sendAll(server, settings);
            }
        });
        registry.events().onBrokenFile(file -> {
            MinecraftServer server = running.get();
            if (server != null) {
                OpsNotice.brokenFile(server, file, texts);
            }
        });
        registry.events().onProblemsFound((modId, report) -> {
            MinecraftServer server = running.get();
            if (server != null) {
                OpsNotice.problemsFound(server, modId, report, texts);
            }
        });
    }

    static void useServerThread(ConfigRegistry registry, Executor serverThread, boolean dedicated) {
        registry.useExecutor(Side.RULES, serverThread);
        if (dedicated) {
            registry.useExecutor(Side.LOCAL, serverThread);
        }
    }

    static void dropServerThread(ConfigRegistry registry, boolean dedicated) {
        registry.useExecutor(Side.RULES, Runnable::run);
        if (dedicated) {
            registry.useExecutor(Side.LOCAL, Runnable::run);
        }
    }
}
