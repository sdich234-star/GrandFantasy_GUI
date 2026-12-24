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

import java.util.ArrayList;
import java.util.List;

/**
 * Minimal custom title screen: only the custom background and the vanilla
 * interactive controls are rendered. Vanilla title decorations and footer
 * text are intentionally not rendered.
 */
@Mod.EventBusSubscriber(modid = GrandFantasyGui.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MainMenuBackground {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation(GrandFantasyGui.MOD_ID, "textures/gui/main_menu_background.png");
    private static final int TEXTURE_WIDTH = 1280;
    private static final int TEXTURE_HEIGHT = 720;
    private static final int SCREEN_MARGIN = 16;
    private static final int BUTTON_GAP = 6;
    private static final int COLUMN_GAP = 12;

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
            layoutButtons();
        }

        /**
         * Keeps vanilla button order and dimensions at normal GUI sizes.
         * On unusually small viewports, controls wrap into extra columns and
         * are scaled only as a last resort so none can leave the screen.
         */
        private void layoutButtons() {
            List<AbstractWidget> buttons = new ArrayList<>();
            int maxWidth = 1;
            int maxHeight = 1;

            for (Renderable renderable : this.renderables) {
                if (renderable instanceof AbstractWidget widget) {
                    buttons.add(widget);
                    maxWidth = Math.max(maxWidth, widget.getWidth());
                    maxHeight = Math.max(maxHeight, widget.getHeight());
                }
            }

            if (buttons.isEmpty()) {
                return;
            }

            int availableWidth = Math.max(1, this.width - SCREEN_MARGIN * 2);
            int availableHeight = Math.max(1, this.height - SCREEN_MARGIN * 2);
            int rowsPerColumn = Math.max(1, (availableHeight + BUTTON_GAP) / (maxHeight + BUTTON_GAP));
            int columns = (buttons.size() + rowsPerColumn - 1) / rowsPerColumn;

            float widthScale = Math.min(1.0F,
                    (float) Math.max(1, availableWidth - (columns - 1) * COLUMN_GAP)
                            / (float) (columns * maxWidth));
            float heightScale = Math.min(1.0F,
                    (float) Math.max(1, availableHeight - (rowsPerColumn - 1) * BUTTON_GAP)
                            / (float) (rowsPerColumn * maxHeight));
            float scale = Math.min(widthScale, heightScale);

            int cellWidth = Math.max(1, Math.round(maxWidth * scale));
            int cellHeight = Math.max(1, Math.round(maxHeight * scale));
            int columnWidth = cellWidth + COLUMN_GAP;
            int rowHeight = cellHeight + BUTTON_GAP;

            for (int i = 0; i < buttons.size(); i++) {
                AbstractWidget widget = buttons.get(i);
                int column = i / rowsPerColumn;
                int row = i % rowsPerColumn;

                int newWidth = Math.max(1, Math.round(widget.getWidth() * scale));
                int newHeight = Math.max(1, Math.round(widget.getHeight() * scale));
                if (newWidth != widget.getWidth()) {
                    widget.setWidth(newWidth);
                }
                if (newHeight != widget.getHeight()) {
                    widget.setHeight(newHeight);
                }

                int x = SCREEN_MARGIN + column * columnWidth;
                int y = SCREEN_MARGIN + row * rowHeight;
                widget.setX(Math.min(x, Math.max(0, this.width - widget.getWidth())));
                widget.setY(Math.min(y, Math.max(0, this.height - widget.getHeight())));
            }
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            // Do not call TitleScreen/Screen.render: it draws the Minecraft logo,
            // yellow splash, copyright and version/mod footer text.
            drawBackground(graphics);

            // Render only vanilla widgets, with their sprites transparent.
            // Rendering still updates hover state; Screen retains click handling.
            for (Renderable renderable : this.renderables) {
                if (renderable instanceof AbstractWidget widget && widget.visible) {
                    widget.setAlpha(0.0F);
                    widget.render(graphics, mouseX, mouseY, partialTick);

                    if (!widget.getMessage().getString().isEmpty()) {
                        int color = widget.isHovered() ? 0xFFFFA0 : 0xFFFFFFFF;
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
