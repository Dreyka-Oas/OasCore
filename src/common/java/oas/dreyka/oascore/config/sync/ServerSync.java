package oas.dreyka.oascore.config.sync;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import oas.dreyka.oascore.config.sync.payload.OasPacket;
import oas.dreyka.oascore.config.sync.payload.OpenScreenRequestPayload;
import oas.dreyka.oascore.config.sync.screen.ScreenRequests;
import oas.dreyka.oascore.config.watch.ServerExecutor;
import oas.dreyka.oascore.platform.ServerNetwork;
import oas.dreyka.oascore.platform.SteadyClock;

/** The server half: sends the rules to players, answers their screen and their edits. */
public final class ServerSync {
    private final ConfigRegistry registry;
    private final ModTexts texts;
    private final ScreenRequests screens = new ScreenRequests(SteadyClock::millis);
    private final AtomicReference<MinecraftServer> running = new AtomicReference<>();

    public ServerSync(ConfigRegistry registry, ModTexts texts) {
        this.registry = registry;
        this.texts = texts;
        registry.events().onRulesChanged(settings -> whileRunning(server -> RuleBroadcast.sendAll(server, settings)));
        registry.events().onBrokenFile(file -> whileRunning(server -> OpsNotice.brokenFile(server, file, registry, texts)));
        registry.events().onProblemsFound((modId, report) ->
            whileRunning(server -> OpsNotice.problemsFound(server, modId, report, registry, texts)));
    }

    /** Before the worlds load. */
    public void starting(MinecraftServer server) {
        useServerThread(registry, untilStopped(server), server.isDedicatedServer());
    }

    public void started(MinecraftServer server) {
        running.set(server);
    }

    public void stopped(MinecraftServer server) {
        running.set(null);
        screens.forget();
        dropServerThread(registry, server.isDedicatedServer());
    }

    public void joined(MinecraftServer server, ServerPlayer player) {
        RuleBroadcast.sendEverything(player, registry);
        OpsNotice.onJoin(server, player, registry, texts);
    }

    public void receive(MinecraftServer server, ServerPlayer player, OasPacket packet) {
        if (packet instanceof OpenScreenRequestPayload) {
            screens.request(player.getUUID(), () -> sendScreen(server, player.getUUID()), (task, delay) ->
                CompletableFuture.delayedExecutor(delay, TimeUnit.MILLISECONDS, untilStopped(server)).execute(task));
        } else if (packet instanceof EditRulePayload edit) {
            RuleEdits.handle(server, player, edit, registry).ifPresent(result -> answer(player, result));
        }
    }

    private void sendScreen(MinecraftServer server, UUID id) {
        ServerPlayer player = server.getPlayerList().getPlayer(id);
        if (player != null) {
            answer(player, RuleEdits.schemaFor(server, player, registry, texts));
        }
    }

    /** A player who never announced the packets of OasCore gets nothing: NeoForge would raise an error for each answer. */
    private static void answer(ServerPlayer player, OasPacket packet) {
        if (ServerNetwork.canSend(player, packet.kind())) {
            ServerNetwork.send(player, packet);
        }
    }

    private static Executor untilStopped(MinecraftServer server) {
        return new ServerExecutor(server, () -> !server.isRunning() || server.isStopped());
    }

    private void whileRunning(Consumer<MinecraftServer> action) {
        MinecraftServer server = running.get();
        if (server != null) {
            action.accept(server);
        }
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
