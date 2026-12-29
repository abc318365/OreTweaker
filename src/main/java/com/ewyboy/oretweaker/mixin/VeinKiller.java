package com.ewyboy.oretweaker.mixin;

import com.ewyboy.oretweaker.config.Settings;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.OreVeinifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OreVeinifier.class)
public class VeinKiller {
    // Leave NoiseGeneratorSettings.oreVeinsEnabled() intact. The worldgen codec reads
    // that accessor too. A null filler result lets the normal base stone pass through.
    @Inject(method = "create", at = @At("HEAD"), cancellable = true)
    private static void oretweaker$disableVeins(CallbackInfoReturnable<NoiseChunk.BlockStateFiller> result) {
        if (Settings.settingSpec.isLoaded() && Settings.SETTINGS.disableLargeVeins.get()) {
            result.setReturnValue(context -> null);
        }
    }
}
