package me.matl114.slimemodernui;

import me.matl114.hacks.MainTasks;
import me.matl114.managers.config.Config;
import me.matl114.managers.config.ConfigLoader;
import me.matl114.plugins.SlimefunHelperPlugin;
import me.matl114.slimemodernui.modules.ModernUiModule;
import me.matl114.versioned.ModVersion;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public final class SlimePlugin implements SlimefunHelperPlugin {
    public static final String MOD_ID = "slime-modern-ui";

    @Override
    public void onConfigBootstrap() {

    }

    @Override
    public void onListenerBootstrap() {}

    @Override
    public void onModuleBootstrap() {
        MainTasks.getModuleManager().registerFactories(manager -> new ModernUiModule().register(manager));
    }

    @Override
    public void postInitialize() {}

    @Override
    public String getPluginId() {
        return MOD_ID;
    }

    @Override
    public ModVersion getMinimumVersion() {
        return ModVersion.parse("1.2.2.1");
    }

    @Override
    public ModContainer getContainer() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .orElseThrow(() -> new IllegalStateException("Slime Modern UI plugin mod container not found."));
    }
}
