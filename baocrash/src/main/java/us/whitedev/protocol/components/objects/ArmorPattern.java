package us.whitedev.protocol.components.objects;

import net.minecraft.nbt.NbtCompound;

public record ArmorPattern(String assetId, int templateItem, NbtCompound tag, boolean isDecal) {}
