package oas.dreyka.oascore.client.entry;

import java.time.Clock;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.client.view.ChatLine;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.storage.ConfigHome;

public final class SettingsHint {
    public static final String COMMAND = "/oas";
    static final int DELAY_TICKS = 40;

    private final Supplier<HintSetting> opener;
    private HintSetting setting;
    private int ticksInWorld;

    SettingsHint(Supplier<HintSetting> opener) {
        this.opener = opener;
    }

    public static Runnable onTicks(ConfigRegistry registry) {
        SettingsHint hint = new SettingsHint(SettingsHint::openSetting);
        return () -> {
            Minecraft client = Minecraft.getInstance();
            hint.tick(client.player != null,
                () -> !registry.registered().isEmpty() && OpenRights.canOpen(client, registry),
                () -> ChatLine.show(client.player, message()));
        };
    }

    void tick(boolean inWorld, BooleanSupplier useful, Runnable say) {
        if (!inWorld) {
            ticksInWorld = 0;
            return;
        }
        if (ticksInWorld == DELAY_TICKS || ++ticksInWorld < DELAY_TICKS || !useful.getAsBoolean()) {
            return;
        }
        if (setting == null) {
            setting = opener.get();
        }
        if (setting.takeTurn()) {
            say.run();
        }
    }

    static Component message() {
        Component link = Component.translatable("oascore.hint.open").withStyle(style ->
            ChatLine.running(style, COMMAND).withColor(ChatFormatting.AQUA).withUnderlined(true));
        return Component.translatable("oascore.hint.settings", link);
    }

    private static HintSetting openSetting() {
        ConfigHome home = ConfigHome.fromLoader("oascore");
        ConfigRegistry own = new ConfigRegistry(home.oasRoot(), true, Clock.systemDefaultZone(), ModTexts.fromLoader());
        own.useExecutor(Side.DISPLAY, ClientSync.ticks());
        return new HintSetting(own);
    }
}
