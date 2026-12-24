package com.grandfantasy.gui.client;

import com.grandfantasy.gui.GrandFantasyGui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Customizes the vanilla title screen background for Minecraft 1.20.1.
 * TitleScreen renders its panorama directly from render(), rather than using
 * Screen.renderBackground(), so the background is drawn after the vanilla
 * screen and the interactive widgets are then drawn again above it.
 */
@Mod.EventBusSubscriber(modid = GrandFantasyGui.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MainMenuBackground {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation(GrandFantasyGui.MOD_ID, "textures/gui/main_menu_background.png");
    private static final ResourceLocation MINECRAFT_LOGO =
            new ResourceLocation("minecraft", "textures/gui/title/minecraft.png");
    private static final int TEXTURE_WIDTH = 1280;
    private static final int TEXTURE_HEIGHT = 720;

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
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            // Let vanilla update/render its normal title screen first.
            super.render(graphics, mouseX, mouseY, partialTick);

            // Replace the panorama with the supplied image.
            drawBackground(graphics);

            // Restore the vanilla logo and interactive controls above our image.
            int logoX = (this.width - 256) / 2;
            graphics.blit(MINECRAFT_LOGO, logoX, 30, 0.0F, 0.0F, 256, 64, 256, 64);

            for (Renderable renderable : this.renderables) {
                renderable.render(graphics, mouseX, mouseY, partialTick);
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
