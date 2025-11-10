package com.devmaster.bone_meal_revival.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.List;

public class BlacklistConfig {

    public static ForgeConfigSpec COMMON_CONFIG;

    // ---- Case toggles ----
    public static ForgeConfigSpec.BooleanValue ENABLE_DEAD_BUSH;
    public static ForgeConfigSpec.BooleanValue ENABLE_DIRT;
    public static ForgeConfigSpec.BooleanValue ENABLE_NETHERRACK;
    public static ForgeConfigSpec.BooleanValue ENABLE_SAND;
    public static ForgeConfigSpec.BooleanValue ENABLE_CORAL;

    // ---- Per-case block blacklists ----
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> DEAD_BUSH_BLACKLIST;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> DIRT_BLACKLIST;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> NETHERRACK_BLACKLIST;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> SAND_BLACKLIST;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> CORAL_BLACKLIST;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        // ====================
        // Bone Meal Revival Section
        // ====================
        builder.push("Bone Meal Revival");

        ENABLE_DEAD_BUSH = builder
                .comment("Enable bone meal use on Dead Bushes (turns into plants, crops, saplings, etc.)")
                .define("enableDeadBush", true);

        ENABLE_DIRT = builder
                .comment("Enable bone meal use on Dirts (turns into grasses/mycelium/podzol)")
                .define("enableDirt", true);

        ENABLE_CORAL = builder
                .comment("Enable bone meal use on Dead Coral (revives into living corals)")
                .define("enableCoral", true);


        ENABLE_NETHERRACK = builder
                .comment("Enable bone meal use on Netherrack (turns into Nyliums)")
                .define("enableNetherrack", true);

        ENABLE_SAND = builder
                .comment("Enable bone meal use on Sands (turns into Dirts)")
                .define("enableSand", true);

        DIRT_BLACKLIST = builder
                .comment("Blocks that will not be selected when bone mealing Dirt")
                .defineList("dirtBlacklist",
                        Arrays.asList(),
                        o -> o instanceof String && isValidBlock((String) o));

        NETHERRACK_BLACKLIST = builder
                .comment("Blocks that will not be selected when bone mealing Netherrack")
                .defineList("netherrackBlacklist",
                        Arrays.asList(),
                        o -> o instanceof String && isValidBlock((String) o));

        DEAD_BUSH_BLACKLIST = builder
                .comment("Blocks that will not be selected when bone mealing a Dead Bush")
                .defineList("deadBushBlacklist",
                        Arrays.asList(),
                        o -> o instanceof String && isValidBlock((String) o));

        SAND_BLACKLIST = builder
                .comment("Blocks that will not be selected when bone mealing Sand")
                .defineList("sandBlacklist",
                        Arrays.asList(),
                        o -> o instanceof String && isValidBlock((String) o));


        CORAL_BLACKLIST = builder
                .comment("Blocks that will not be selected when bone mealing Dead Corals")
                .defineList("coralBlacklist",
                        Arrays.asList(),
                        o -> o instanceof String && isValidBlock((String) o));

        builder.pop();

        COMMON_CONFIG = builder.build();
    }

    private static boolean isValidBlock(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl == null) return false;
        return ForgeRegistries.BLOCKS.containsKey(rl);
    }

}
