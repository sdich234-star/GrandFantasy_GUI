package com.grandfantasy.gui.client;

import com.grandfantasy.gui.GrandFantasyGui;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GrandFantasyGui.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MainMenuBackground {
    private static final ResourceLocation BACKGROUND = new ResourceLocation(GrandFantasyGui.MOD_ID, "textures/gui/main_menu_background.png");
    private static final int TEXTURE_WIDTH = 1280;
    private static final int TEXTURE_HEIGHT = 720;

    private MainMenuBackground() {}

    @SubscribeEvent
    public static void onBackgroundRendered(ScreenEvent.BackgroundRendered event) {
        if (!(event.getScreen() instanceof TitleScreen)) return;

        int screenWidth = event.getGuiGraphics().guiWidth();
        int screenHeight = event.getGuiGraphics().guiHeight();
        float screenAspect = (float) screenWidth / (float) screenHeight;
        float imageAspect = (float) TEXTURE_WIDTH / (float) TEXTURE_HEIGHT;
        int sourceX = 0, sourceY = 0;
        int sourceWidth = TEXTURE_WIDTH, sourceHeight = TEXTURE_HEIGHT;

        if (screenAspect > imageAspect) {
            sourceHeight = Math.round(TEXTURE_WIDTH / screenAspect);
            sourceY = (TEXTURE_HEIGHT - sourceHeight) / 2;
        } else if (screenAspect < imageAspect) {
            sourceWidth = Math.round(TEXTURE_HEIGHT * screenAspect);
            sourceX = (TEXTURE_WIDTH - sourceWidth) / 2;
        }

        event.getGuiGraphics().blit(BACKGROUND, 0, 0, screenWidth, screenHeight,
                (float) sourceX, (float) sourceY, sourceWidth, sourceHeight,
                TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }
}
