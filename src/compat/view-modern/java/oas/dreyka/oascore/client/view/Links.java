package oas.dreyka.oascore.client.view;

import java.net.URI;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;

/** Opens a page in the browser of the player, who is asked first. */
public final class Links {
    private Links() {
    }

    public static void ask(Screen owner, String link) {
        ConfirmLinkScreen.confirmLinkNow(owner, URI.create(link));
    }
}
