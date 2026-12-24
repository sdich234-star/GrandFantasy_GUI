package com.grandfantasy.gui;

import com.grandfantasy.gui.client.MainMenuBackground;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(GrandFantasyGui.MOD_ID)
public final class GrandFantasyGui {
    public static final String MOD_ID = "grandfantasy_gui";

    public GrandFantasyGui() {
        MinecraftForge.EVENT_BUS.register(MainMenuBackground.class);
    }
}
