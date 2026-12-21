package oas.dreyka.oascore.client.view;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import oas.dreyka.oascore.game.Names;

/** What the screens draw with. Each group of versions has its own class of this name, over the drawing calls of the game. */
public final class Canvas {
    private static final ResourceLocation WIDGETS = Names.of("minecraft:textures/gui/widgets.png");
    private static final String SCROLLER = "minecraft:widget/scroller";
    private static final String SCROLLER_TRACK = "minecraft:widget/scroller_background";
    private static final Map<String, ResourceLocation> IDS = new HashMap<>();
    private static final int BUTTON_TEXTURE_WIDTH = 200;
    private static final int BUTTON_TEXTURE_HEIGHT = 20;
    private static final int BUTTON_BORDER = 4;
    private static final int FIRST_BUTTON_V = 46;
    private static final int TRACK_COLOR = 0xFF000000;
    private static final int HANDLE_SHADOW = 0xFF808080;
    private static final int HANDLE_COLOR = 0xFFC0C0C0;
    private static final int ON_TOP_LAYER = 200;

    private final GuiGraphics graphics;

    public Canvas(GuiGraphics graphics) {
        this.graphics = graphics;
    }

    public void text(Font font, String text, int x, int y, int color) {
        graphics.drawString(font, text, x, y, color);
    }

    public void text(Font font, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x, y, color);
    }

    public void text(Font font, FormattedCharSequence text, int x, int y, int color) {
        graphics.drawString(font, text, x, y, color);
    }

    public void centered(Font font, String text, int x, int y, int color) {
        graphics.drawCenteredString(font, text, x, y, color);
    }

    public void centered(Font font, Component text, int x, int y, int color) {
        graphics.drawCenteredString(font, text, x, y, color);
    }

    public void fill(int left, int top, int right, int bottom, int color) {
        graphics.fill(left, top, right, bottom, color);
    }

    public void button(int x, int y, int width, int height, boolean active, boolean lit) {
        int row = !active ? 0 : lit ? 2 : 1;
        RenderSystem.enableBlend();
        graphics.blitNineSliced(WIDGETS, x, y, width, height, BUTTON_TEXTURE_HEIGHT, BUTTON_BORDER, BUTTON_TEXTURE_WIDTH,
            BUTTON_TEXTURE_HEIGHT, 0, FIRST_BUTTON_V + row * BUTTON_TEXTURE_HEIGHT);
    }

    /** This version has no sprites: the ones of the game are drawn by hand, or come from pictures of this mod. */
    public void sprite(String name, int x, int y, int width, int height) {
        if (name.equals(SCROLLER_TRACK)) {
            graphics.fill(x, y, x + width, y + height, TRACK_COLOR);
        } else if (name.equals(SCROLLER)) {
            graphics.fill(x, y, x + width, y + height, HANDLE_SHADOW);
            graphics.fill(x, y, x + width - 1, y + height - 1, HANDLE_COLOR);
        } else {
            RenderSystem.enableBlend();
            graphics.blit(picture(name), x, y, width, height, 0, 0, 1, 1, 1, 1);
        }
    }

    public void spritePart(String name, int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        RenderSystem.enableBlend();
        graphics.blit(picture(name), x, y, u, v, width, height, spriteWidth, spriteHeight);
    }

    private static ResourceLocation picture(String name) {
        String path = name.substring(name.indexOf(':') + 1);
        return id("oascore:textures/gui/sprites/" + path + ".png");
    }

    public void texture(String name, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight) {
        RenderSystem.enableBlend();
        graphics.blit(id(name), x, y, u, v, width, height, textureWidth, textureHeight);
    }

    public void item(ItemStack stack, int x, int y) {
        graphics.renderItem(stack, x, y);
    }

    /** Shown over everything else once the screen is drawn. */
    public void tooltip(Font font, List<FormattedCharSequence> lines, int mouseX, int mouseY) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen != null) {
            screen.setTooltipForNextRenderPass(lines);
        }
    }

    /** The dark frame of the tooltips, around the given area. */
    public void frame(int x, int y, int width, int height) {
        graphics.drawManaged(() -> TooltipRenderUtil.renderTooltipBackground(graphics, x, y, width, height, 0));
    }

    /** Draws over what is already there, texts included. */
    public void onTop(Runnable drawing) {
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, ON_TOP_LAYER);
        drawing.run();
        graphics.pose().popPose();
    }

    public void clip(int left, int top, int right, int bottom) {
        graphics.enableScissor(left, top, right, bottom);
    }

    public void unclip() {
        graphics.disableScissor();
    }

    public void draw(AbstractWidget widget, int mouseX, int mouseY) {
        widget.render(graphics, mouseX, mouseY, 0);
    }

    private static ResourceLocation id(String name) {
        return IDS.computeIfAbsent(name, Names::of);
    }
}
