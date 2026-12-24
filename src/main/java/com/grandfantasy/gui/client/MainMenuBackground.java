package com.grandfantasy.gui.client;

import com.grandfantasy.gui.GrandFantasyGui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Customizes the vanilla title screen for Minecraft 1.20.1.
 * The vanilla screen is rendered first so its normal controls and actions remain
 * available. The custom background is then drawn over vanilla decorations, and
 * the controls are rendered again with transparent visuals.
 */
@Mod.EventBusSubscriber(modid = GrandFantasyGui.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MainMenuBackground {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation(GrandFantasyGui.MOD_ID, "textures/gui/main_menu_background.png");
    private static final int TEXTURE_WIDTH = 1280;
    private static final int TEXTURE_HEIGHT = 720;
    private static final int BUTTON_LEFT = 28;
    private static final int BUTTON_TOP_OFFSET = 48;
    private static final int BUTTON_GAP = 5;

    private MainMenuBackground() {}

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        Screen screen = event.getNewScreen();
        if (screen instanceof TitleScreen && !(screen instanceof CustomTitleScreen)) {
            event.setNewScreen(new CustomTitleScreen());
        }
    }

    private static final class CustomTitleScreen extends TitleScreen {
        @Override
        protected void init() {
            super.init();

            // Keep the original widget creation order, but arrange the controls
            // as one left-aligned column with a small margin from the screen edge.
            int y = Math.max(24, this.height / 4 + BUTTON_TOP_OFFSET);
            for (Renderable renderable : this.renderables) {
                if (renderable instanceof AbstractWidget widget) {
                    widget.setX(BUTTON_LEFT);
                    widget.setY(y);
                    y += widget.getHeight() + BUTTON_GAP;
                }
            }
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            // Vanilla updates the screen and keeps all normal click/keyboard behavior.
            super.render(graphics, mouseX, mouseY, partialTick);

            // Cover the vanilla logo, splash text, panorama and both footer text areas.
            drawBackground(graphics);

            // Keep the original widgets interactive, but hide their button sprites.
            // Their labels are drawn separately so only the text remains visible.
            for (Renderable renderable : this.renderables) {
                if (renderable instanceof AbstractWidget widget) {
                    widget.setAlpha(0.0F);
                }
                renderable.render(graphics, mouseX, mouseY, partialTick);
            }

            for (Renderable renderable : this.renderables) {
                if (renderable instanceof AbstractWidget widget && !widget.getMessage().getString().isEmpty()) {
                    int color = widget.isHovered() ? 0xFFFFA0 : 0xFFFFFF;
                    int textY = widget.getY() + (widget.getHeight() - 8) / 2;
                    graphics.drawCenteredString(this.font, widget.getMessage(),
                            widget.getX() + widget.getWidth() / 2, textY, color);
                }
            }
        }

        private void drawBackground(GuiGraphics graphics) {
            int screenWidth = this.width;
            int screenHeight = this.height;
            float screenAspect = (float) screenWidth / (float) screenHeight;
            float imageAspect = (float) TEXTURE_WIDTH / (float) TEXTURE_HEIGHT;

            int sourceX = 0;
            int sourceY = 0;
            int sourceWidth = TEXTURE_WIDTH;
            int sourceHeight = TEXTURE_HEIGHT;

            // Fill the screen without stretching; crop only the excess dimension.
            if (screenAspect > imageAspect) {
                sourceHeight = Math.round(TEXTURE_WIDTH / screenAspect);
                sourceY = (TEXTURE_HEIGHT - sourceHeight) / 2;
            } else if (screenAspect < imageAspect) {
                sourceWidth = Math.round(TEXTURE_HEIGHT * screenAspect);
                sourceX = (TEXTURE_WIDTH - sourceWidth) / 2;
            }

            graphics.blit(BACKGROUND, 0, 0, screenWidth, screenHeight,
                    (float) sourceX, (float) sourceY, sourceWidth, sourceHeight,
                    TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }
    }
}
