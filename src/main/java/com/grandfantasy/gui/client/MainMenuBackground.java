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
 * Custom title screen: renders the custom background and the original
 * interactive vanilla controls, without vanilla title decorations or footer.
 */
@Mod.EventBusSubscriber(modid = GrandFantasyGui.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MainMenuBackground {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation(GrandFantasyGui.MOD_ID, "textures/gui/main_menu_background.png");
    private static final int TEXTURE_WIDTH = 1280;
    private static final int TEXTURE_HEIGHT = 720;
    private static final int SCREEN_MARGIN = 12;
    private static final int PREFERRED_GAP = 6;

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
         * Repositions the original controls as a left-aligned group.
         * Their vanilla dimensions and order are never changed. If the
         * viewport is short, the group continues in a second column.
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

            int availableHeight = Math.max(1, this.height - SCREEN_MARGIN * 2);
            int availableWidth = Math.max(1, this.width - SCREEN_MARGIN * 2);
            int gap = Math.min(PREFERRED_GAP,
                    Math.max(0, (availableHeight - Math.min(availableHeight, maxHeight)) / Math.max(1, buttons.size() - 1)));

            // Prefer a single vertical column. Add columns only when the
            // complete group cannot fit vertically without shrinking buttons.
            int rowsPerColumn = Math.max(1, (availableHeight + gap) / (maxHeight + gap));
            rowsPerColumn = Math.min(buttons.size(), rowsPerColumn);

            int requiredColumns = (buttons.size() + rowsPerColumn - 1) / rowsPerColumn;
            int columnGap = Math.min(12, Math.max(0, availableWidth - maxWidth));
            int groupHeight = Math.min(availableHeight,
                    rowsPerColumn * maxHeight + Math.max(0, rowsPerColumn - 1) * gap);
            int top = Math.max(0, (this.height - groupHeight) / 2);

            for (int i = 0; i < buttons.size(); i++) {
                AbstractWidget widget = buttons.get(i);
                int column = i / rowsPerColumn;
                int row = i % rowsPerColumn;

                int x = SCREEN_MARGIN + column * (maxWidth + columnGap);
                int y = top + row * (maxHeight + gap);

                // Keep every widget inside the viewport where its original
                // dimensions permit it; never mutate its width or height.
                int maxX = Math.max(0, this.width - widget.getWidth());
                int maxY = Math.max(0, this.height - widget.getHeight());
                widget.setX(Math.max(0, Math.min(x, maxX)));
                widget.setY(Math.max(0, Math.min(y, maxY)));
            }
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            // Intentionally skip vanilla screen rendering: no logo, splash,
            // version/mod labels, copyright or other decorative text.
            drawBackground(graphics);

            // Keep vanilla widgets alive for mouse input and hover state,
            // but hide their standard button plates. Draw only their labels.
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
