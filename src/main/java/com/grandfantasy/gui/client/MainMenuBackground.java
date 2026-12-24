package com.grandfantasy.gui.client;

import com.grandfantasy.gui.GrandFantasyGui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Custom title screen: renders the custom background and the original
 * interactive vanilla controls, without vanilla title decorations or footer.
 */
@Mod.EventBusSubscriber(modid = GrandFantasyGui.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MainMenuBackground {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation(GrandFantasyGui.MOD_ID, "textures/gui/main_menu_background.png");
    private static final int TEXTURE_WIDTH = 1280;
    private static final int TEXTURE_HEIGHT = 720;
    private static final int BUTTON_SHIFT_LEFT = 70;
    private static final int BUTTON_SHIFT_DOWN = 12;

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
            // Hide the accessibility control completely, including its hitbox.
            String accessibilityLabel = Component.translatable("accessibility.button").getString();
            for (Renderable renderable : this.renderables) {
                if (renderable instanceof AbstractWidget widget) {
                    if (widget.getMessage().getString().equals(accessibilityLabel)) {
                        widget.visible = false;
                        widget.active = false;
                        continue;
                    }
                    // Preserve vanilla spacing and dimensions while shifting the
                    // complete remaining control layout left and slightly down.
                    widget.setX(Math.max(0, widget.getX() - BUTTON_SHIFT_LEFT));
                    widget.setY(Math.min(this.height - widget.getHeight(),
                            widget.getY() + BUTTON_SHIFT_DOWN));
                }
            }
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            // Skip vanilla screen rendering: no logo, splash, footer or copyright.
            drawBackground(graphics);

            // Keep vanilla widgets for input and hover state, but draw only labels.
            for (Renderable renderable : this.renderables) {
                if (renderable instanceof AbstractWidget widget && widget.visible) {
                    widget.setAlpha(0.0F);
                    widget.render(graphics, mouseX, mouseY, partialTick);

                    String label = widget.getMessage().getString();
                    if (!label.isEmpty()) {
                        int color = widget.isHovered() ? 0xFFFFD080 : 0xFFFFFFFF;
                        int textY = widget.getY() + (widget.getHeight() - 8) / 2;
                        graphics.drawCenteredString(this.font, widget.getMessage(),
                                widget.getX() + widget.getWidth() / 2, textY, color);
                    }
                }
            }
        }

        private void drawBackground(GuiGraphics graphics) {
            int screenWidth = Math.max(1, this.width);
            int screenHeight = Math.max(1, this.height);
            float screenAspect = (float) screenWidth / (float) screenHeight;
            float imageAspect = (float) TEXTURE_WIDTH / (float) TEXTURE_HEIGHT;

            int sourceX = 0;
            int sourceY = 0;
            int sourceWidth = TEXTURE_WIDTH;
            int sourceHeight = TEXTURE_HEIGHT;

            // Fill the viewport without distorting the source image.
            if (screenAspect > imageAspect) {
                sourceHeight = Math.max(1, Math.round(TEXTURE_WIDTH / screenAspect));
                sourceY = (TEXTURE_HEIGHT - sourceHeight) / 2;
            } else if (screenAspect < imageAspect) {
                sourceWidth = Math.max(1, Math.round(TEXTURE_HEIGHT * screenAspect));
                sourceX = (TEXTURE_WIDTH - sourceWidth) / 2;
            }

            graphics.blit(BACKGROUND, 0, 0, screenWidth, screenHeight,
                    (float) sourceX, (float) sourceY, sourceWidth, sourceHeight,
                    TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }
    }
}
