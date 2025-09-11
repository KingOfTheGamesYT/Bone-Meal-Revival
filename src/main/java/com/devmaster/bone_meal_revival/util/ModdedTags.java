package com.devmaster.bone_meal_revival.util;

import net.minecraft.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ResourceLocation;

import net.minecraftforge.common.Tags.IOptionalNamedTag;

public class ModdedTags {
    public static final IOptionalNamedTag<Block> TINKERS_SLIMY_NYLIUM =
            BlockTags.createOptional(new ResourceLocation("tconstruct", "slimy_nylium"));
    public static final IOptionalNamedTag<Block> CA_CRYSTAL_VEGETATION =
            BlockTags.createOptional(new ResourceLocation("chaosawakens", "crystal_vegetation"));
}
