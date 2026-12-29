package com.ewyboy.oretweaker;

import com.ewyboy.oretweaker.config.Settings;
import com.ewyboy.oretweaker.json.DirectoryHandler;
import com.ewyboy.oretweaker.json.InfoHandler;
import com.ewyboy.oretweaker.json.JSONHandler;
import com.ewyboy.oretweaker.tweaking.GeneratedPack;
import com.ewyboy.oretweaker.tweaking.OreManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(OreTweaker.MOD_ID)
public class OreTweaker {
    public static final String MOD_ID = "oretweaker";

    // Forge 47.2.0 constructs mods through a no-argument constructor. The newer
    // injected FMLJavaModLoadingContext does not extend ModLoadingContext there.
    @SuppressWarnings("removal")
    public OreTweaker() {
        DirectoryHandler.setup();
        Settings.setup(ModLoadingContext.get());
        InfoHandler.setup();

        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        OreManager.SERIALIZERS.register(bus);
        bus.addListener(GeneratedPack::addPackFinder);
        bus.addListener(this::loadComplete);
    }

    private void loadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(JSONHandler::loadComplete);
    }
}
