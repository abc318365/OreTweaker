package com.ewyboy.oretweaker.util;

import net.minecraft.resources.ResourceLocation;

/** ResourceLocation.parse was only backported in later Forge 47 releases. */
public final class ResourceIds {
    private ResourceIds() {}

    public static ResourceLocation parse(String value) {
        ResourceLocation id = ResourceLocation.tryParse(value);
        if (id == null || id.getPath().isEmpty() || value.startsWith(":")) {
            throw new IllegalArgumentException("Invalid resource location '" + value + "'");
        }
        return id;
    }
}
