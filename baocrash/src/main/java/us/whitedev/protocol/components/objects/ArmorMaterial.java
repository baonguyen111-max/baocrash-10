package us.whitedev.protocol.components.objects;

import net.minecraft.nbt.NbtCompound;

import java.util.Map;

public record ArmorMaterial(String assetName, int ingredient, Map<String, String> armorMaterials, NbtCompound tag) {}
