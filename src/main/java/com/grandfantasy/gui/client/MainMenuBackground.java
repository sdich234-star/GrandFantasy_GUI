package com.grandfantasy.gui.client;

import com.grandfantasy.gui.GrandFantasyGui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Replaces the vanilla title screen with a title screen whose background is
 * rendered from the mod's own texture. TitleScreen overrides
 * Screen.renderBackground, so ScreenEvent.BackgroundRendered is not fired
 * for the vanilla title screen in Forge 1.20.1.
 */
@Mod.EventBusSubscriber(modid = GrandFantasyGui.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MainMenuBackground {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation(GrandFantasyGui.MOD_ID, "textures/gui/main_menu_background.png");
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
        public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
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
