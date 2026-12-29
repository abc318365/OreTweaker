package com.ewyboy.oretweaker;

import com.ewyboy.oretweaker.config.Settings;
import com.ewyboy.oretweaker.json.DirectoryHandler;
import com.ewyboy.oretweaker.json.InfoHandler;
import com.ewyboy.oretweaker.json.JSONHandler;
import com.ewyboy.oretweaker.tweaking.GeneratedPack;
import com.ewyboy.oretweaker.tweaking.OreManager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;

@Mod(OreTweaker.MOD_ID)
public class OreTweaker {
    public static final String MOD_ID = "oretweaker";

    public OreTweaker(IEventBus bus, ModContainer container) {
        DirectoryHandler.setup();
        Settings.setup(container);
        InfoHandler.setup();

        OreManager.SERIALIZERS.register(bus);
        bus.addListener(GeneratedPack::addPackFinder);
        bus.addListener(this::loadComplete);
    }

    private void loadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(JSONHandler::loadComplete);
    }
}
