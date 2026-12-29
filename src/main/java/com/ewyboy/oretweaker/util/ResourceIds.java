package com.ewyboy.oretweaker.util;

import net.minecraft.resources.ResourceLocation;

/** Reject missing namespace and path components in user-supplied identifiers. */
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
