package com.devmaster.bone_meal_revival.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModdedTags {
    public static final TagKey<Block> TINKERS_SLIMY_NYLIUM =
            TagKey.create(Registries.BLOCK, new ResourceLocation("tconstruct", "slimy_nylium"));
    public static final TagKey<Block> CA_CRYSTAL_VEGETATION =
            TagKey.create(Registries.BLOCK, new ResourceLocation("chaosawakens", "crystal_vegetation"));
}
