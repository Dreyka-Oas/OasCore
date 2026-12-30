package oas.dreyka.oascore.client.view;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public final class ChatLine {
    private ChatLine() {
    }

    public static void show(LocalPlayer player, Component line) {
        player.displayClientMessage(line, false);
    }

    public static Style running(Style style, String command) {
        return style.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command));
    }
}
