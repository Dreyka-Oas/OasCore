package oas.dreyka.oascore.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.gametest.demo.DemoOptions;
import oas.dreyka.oascore.gametest.screen.ScreenSteps;
import oas.dreyka.oascore.gametest.screen.TestScreens;

public final class FallbackIconClientGameTest implements FabricClientGameTest {
    private static final Identifier FALLBACK = Identifier.fromNamespaceAndPath("oascore", "icon/unknown_mod");
    private static final int SETTLE_TICKS = 10;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1920, 1080);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientLevel().waitForChunksRender();
            TestScreens.useLanguage(context, "en_us");
            capture(context, "wide");
            context.getInput().resizeWindow(640, 480);
            capture(context, "narrow");
            context.getInput().resizeWindow(1920, 1080);
            context.setScreen(() -> null);
            boolean stitched = context.computeOnClient(client -> {
                TextureAtlas gui = client.getAtlasManager().getAtlasOrThrow(AtlasIds.GUI);
                return gui.getSprite(FALLBACK) != gui.missingSprite();
            });
            ScreenSteps.check(stitched, "the neutral icon " + FALLBACK + " in the GUI atlas");
        }
    }

    private static void capture(ClientGameTestContext context, String size) {
        ConfigScreen screen = TestScreens.openSettings(context, DemoOptions.MOD_ID);
        ScreenSteps.await(context, "the demo settings drawn with the server's rules", client ->
            screen.model().state() == ScreenModel.State.SERVER);
        context.waitTicks(SETTLE_TICKS);
        context.takeScreenshot("oascore-fallback-icon-" + size);
    }
}
