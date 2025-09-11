package com.devmaster.bone_meal_revival.world.gen;

import com.devmaster.bone_meal_revival.config.BlacklistConfig;
import com.devmaster.bone_meal_revival.util.ModdedTags;

import net.minecraft.block.*;
import net.minecraft.item.ItemStack;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ITag;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import net.minecraftforge.common.Tags;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BoneMealHandler {
    private static final Random RANDOM = new Random();

    // ---- Safe helper for optional tags ----
    private static boolean safeIsIn(Block block, ITag.INamedTag<Block> tag) {
        try {
            return block.isIn(tag);
        } catch (IllegalStateException e) {
            return false; // tag not bound yet or mod missing
        }
    }

    // ---- Blacklist helper ----
    private static boolean stateIsBlacklisted(BlockState state, List<? extends String> blacklist) {
        if (state == null) return false;
        ResourceLocation rl = state.getBlock().getRegistryName();
        return rl != null && blacklist != null && blacklist.contains(rl.toString());
    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBonemeal(BonemealEvent event) {
        if (!(event.getWorld() instanceof ServerWorld)) return;
        ServerWorld world = (ServerWorld) event.getWorld();
        BlockPos pos = event.getPos();
        Block blockAt = world.getBlockState(pos).getBlock();
        ItemStack stack = event.getStack();

        // ---- CASE 1: DEAD BUSH ----
        if (blockAt == Blocks.DEAD_BUSH && BlacklistConfig.ENABLE_DEAD_BUSH.get()) {
            world.playEvent(Constants.WorldEvents.BONEMEAL_PARTICLES, pos, 0);

            if (RANDOM.nextFloat() < 0.45F) {
                List<BlockState> candidates = new ArrayList<>();

                // Reflection: AoA GenericPlantBlock
                Class<?> aoaPlantClass = null;
                try {
                    aoaPlantClass = Class.forName("net.tslat.aoa3.content.block.generation.plants.GenericPlantBlock");
                } catch (ClassNotFoundException ignored) {
                }

                Class<?> aoaStackPlantClass = null;
                try {
                    aoaStackPlantClass = Class.forName("net.tslat.aoa3.content.block.generation.plants.StackablePlant");
                } catch (ClassNotFoundException ignored) {
                }

                Class<?> BetterEndPlantClass = null;
                try {
                    BetterEndPlantClass = Class.forName("mod.beethoven92.betterendforge.common.block.template.PlantBlock");
                } catch (ClassNotFoundException ignored) {
                }

                Class<?> BetterNetherReeds = null;
                try {
                    BetterNetherReeds = Class.forName("someoneelse.betternetherreforged.blocks.BlockNetherReed");
                } catch (ClassNotFoundException ignored) {
                }

                Class<?> BetterNetherPlants = null;
                try {
                    BetterNetherPlants = Class.forName("someoneelse.betternetherreforged.blocks.BlockNetherGrass");
                } catch (ClassNotFoundException ignored) {
                }

                for (Block b : ForgeRegistries.BLOCKS) {
                    String name = b.getRegistryName().getPath();
                    boolean inCA = safeIsIn(b, ModdedTags.CA_CRYSTAL_VEGETATION);

                    if (b instanceof BushBlock
                            && !(b instanceof DoublePlantBlock)
                            || b instanceof SixWayBlock
                            || name.contains("sapling")
                            || inCA
                            || name.contains("crop")
                            || name.equals("dense_grass")
                    ) {
                        if (!name.contains("stem")
                                && !name.equals("huge_lilypad")
                                && !name.equals("moonlit_water_lily")
                                && !name.contains("potted")

                        ) {
                            candidates.add(b.getDefaultState());
                        }
                    }
                    // AoA Plants support
                    if (aoaPlantClass != null && aoaPlantClass.isInstance(b)) {
                        candidates.add(b.getDefaultState());
                    }
                    if (aoaStackPlantClass != null && aoaStackPlantClass.isInstance(b)) {
                        candidates.add(b.getDefaultState());
                    }

                    if (BetterEndPlantClass != null && BetterEndPlantClass.isInstance(b)) {
                        candidates.add(b.getDefaultState());
                    }

                    if (BetterNetherReeds != null && BetterNetherReeds.isInstance(b)) {
                        candidates.add(b.getDefaultState());
                    }

                    if (BetterNetherPlants != null && BetterNetherPlants.isInstance(b)) {
                        candidates.add(b.getDefaultState());
                    }
                }


                candidates.add(Blocks.CACTUS.getDefaultState());
                candidates.add(Blocks.SUGAR_CANE.getDefaultState());
                candidates.add(Blocks.KELP.getDefaultState());

                // apply per-case blacklist (Dead Bush)
                if (!candidates.isEmpty() && BlacklistConfig.DEAD_BUSH_BLACKLIST.get() != null) {
                    candidates.removeIf(state -> stateIsBlacklisted(state, BlacklistConfig.DEAD_BUSH_BLACKLIST.get()));
                }

                if (!candidates.isEmpty()) {
                    BlockState chosen = candidates.get(RANDOM.nextInt(candidates.size()));
                    world.setBlockState(pos, chosen, 3);

                    if (!event.getPlayer().abilities.isCreativeMode) {
                        stack.shrink(1);
                    }
                }
            }
            event.setCanceled(true);
        }

        // ---- CASE 2: DIRT ----
        else if ((blockAt == Tags.Blocks.DIRT)
                && BlacklistConfig.ENABLE_DIRT.get()
                || blockAt.getRegistryName().getPath().contains("dirt")
                || blockAt.getRegistryName().getPath().contains("soil")
                && !blockAt.getRegistryName().getPath().contains("grass")
                && !blockAt.getRegistryName().getPath().contains("crop")
                && !blockAt.getRegistryName().getPath().contains("podzol")
                && !blockAt.getRegistryName().getPath().contains("mycelium")
                && !blockAt.getRegistryName().getPath().contains("skeleton")) {

            world.playEvent(Constants.WorldEvents.BONEMEAL_PARTICLES, pos, 0);

            if (RANDOM.nextFloat() < 0.45F) {
                List<BlockState> overworldGrassTypes = new ArrayList<>();

                // Reflection: AoA GenericPlantBlock
                Class<?> aoaPlantClass = null;
                try {
                    aoaPlantClass = Class.forName("net.tslat.aoa3.content.block.generation.plants.GenericPlantBlock");
                } catch (ClassNotFoundException ignored) {
                }

                Class<?> BetterEndPlantClass = null;
                try {
                    BetterEndPlantClass = Class.forName("mod.beethoven92.betterendforge.common.block.template.PlantBlock");
                } catch (ClassNotFoundException ignored) {
                }

                Class<?> aoaStackPlantClass = null;
                try {
                    aoaStackPlantClass = Class.forName("net.tslat.aoa3.content.block.generation.plants.StackablePlant");
                } catch (ClassNotFoundException ignored) {
                }

                Class<?> BetterNetherPlants = null;
                try {
                    BetterNetherPlants = Class.forName("someoneelse.betternetherreforged.blocks.BlockNetherGrass");
                } catch (ClassNotFoundException ignored) {
                }

                for (Block b : ForgeRegistries.BLOCKS) {
                    String name = b.getRegistryName().getPath();
                    boolean inCA = safeIsIn(b, ModdedTags.CA_CRYSTAL_VEGETATION);
                    boolean inTinkers = safeIsIn(b, ModdedTags.TINKERS_SLIMY_NYLIUM);
                    boolean isAoAPlant = aoaPlantClass != null && aoaPlantClass.isInstance(b);
                    boolean isBetterEndPlant = BetterEndPlantClass != null && BetterEndPlantClass.isInstance(b);
                    boolean isAoAStackPlant = aoaStackPlantClass != null && aoaStackPlantClass.isInstance(b);
                    boolean isBetterNetherPlant = BetterNetherPlants != null && BetterNetherPlants.isInstance(b);

                    if ((name.endsWith("grass_block")
                            || name.endsWith("grass")
                            || name.contains("podzol")
                            || name.contains("mycelium"))
                            && !(b instanceof BushBlock)
                            && !inCA
                            && !inTinkers
                            && !isAoAPlant
                            && !isBetterEndPlant
                            && !isAoAStackPlant
                            && !isBetterNetherPlant
                            && !name.contains("tall")
                            && !name.equals("dense_grass")
                    ) {
                        overworldGrassTypes.add(b.getDefaultState());
                    }
                }

                // apply per-case blacklist (Dirt)
                if (!overworldGrassTypes.isEmpty() && BlacklistConfig.DIRT_BLACKLIST.get() != null) {
                    overworldGrassTypes.removeIf(state -> stateIsBlacklisted(state, BlacklistConfig.DIRT_BLACKLIST.get()));
                }

                if (!overworldGrassTypes.isEmpty()) {
                    BlockState chosen = overworldGrassTypes.get(RANDOM.nextInt(overworldGrassTypes.size()));
                    world.setBlockState(pos, chosen, 3);

                    if (!event.getPlayer().abilities.isCreativeMode) {
                        stack.shrink(1);
                    }
                }
            }
            event.setCanceled(true);
        }

        // ---- CASE 3: NETHERRACK ----
        else if (blockAt == Blocks.NETHERRACK && BlacklistConfig.ENABLE_NETHERRACK.get()) {
            world.playEvent(Constants.WorldEvents.BONEMEAL_PARTICLES, pos, 0);

            if (RANDOM.nextFloat() < 0.45F) {
                List<BlockState> netherGrassTypes = new ArrayList<>();
                for (Block b : ForgeRegistries.BLOCKS) {
                    String name = b.getRegistryName().getPath();
                    boolean isOtherNylium = b.isIn(BlockTags.NYLIUM);
                    boolean isTinkersNylium = safeIsIn(b, ModdedTags.TINKERS_SLIMY_NYLIUM);

                    if (isTinkersNylium) {
                        // ✅ Always allow Tinkers slimy nylium, even if name contains "grass"
                        netherGrassTypes.add(b.getDefaultState());
                    } else if (isOtherNylium) {
                        // ✅ block "fake" nyliums from other mods
                        if (!name.contains("mycelium")
                                && !name.contains("moss")
                                && !name.contains("grass")) {
                            netherGrassTypes.add(b.getDefaultState());
                        }
                    }
                }

                // apply per-case blacklist (Netherrack)
                if (!netherGrassTypes.isEmpty() && BlacklistConfig.NETHERRACK_BLACKLIST.get() != null) {
                    netherGrassTypes.removeIf(state -> stateIsBlacklisted(state, BlacklistConfig.NETHERRACK_BLACKLIST.get()));
                }

                if (!netherGrassTypes.isEmpty()) {
                    BlockState chosen = netherGrassTypes.get(RANDOM.nextInt(netherGrassTypes.size()));
                    world.setBlockState(pos, chosen, 3);

                    if (!event.getPlayer().abilities.isCreativeMode) {
                        stack.shrink(1);
                    }
                }
            }

            event.setCanceled(true);
        }

        // ---- CASE 4: SAND / RED SAND ----
        else if ((blockAt == Blocks.SAND || blockAt == Blocks.RED_SAND) && BlacklistConfig.ENABLE_SAND.get()) {
            world.playEvent(Constants.WorldEvents.BONEMEAL_PARTICLES, pos, 0);

            if (RANDOM.nextFloat() < 0.45F) {
                List<BlockState> dirtTypes = new ArrayList<>();
                for (Block b : ForgeRegistries.BLOCKS) {
                    String name = b.getRegistryName().getPath();
                    if ((b.isIn(Tags.Blocks.DIRT)
                            || name.contains("dirt")
                            || name.contains("soil"))
                            && !name.contains("grass")
                            && !name.contains("crop")
                            && !name.contains("podzol")
                            && !name.contains("mycelium")
                            && !name.contains("skeleton")) {
                        dirtTypes.add(b.getDefaultState());
                    }
                }

                // apply per-case blacklist (Sand)
                if (!dirtTypes.isEmpty() && BlacklistConfig.SAND_BLACKLIST.get() != null) {
                    dirtTypes.removeIf(state -> stateIsBlacklisted(state, BlacklistConfig.SAND_BLACKLIST.get()));
                }

                if (!dirtTypes.isEmpty()) {
                    BlockState chosen = dirtTypes.get(RANDOM.nextInt(dirtTypes.size()));
                    world.setBlockState(pos, chosen, 3);

                    if (!event.getPlayer().abilities.isCreativeMode) {
                        stack.shrink(1);
                    }
                }
            }
            event.setCanceled(true);
        }

        // ---- CASE 5: CORALS (blocks, fans, plants) ----
        else if (blockAt.getRegistryName() != null && BlacklistConfig.ENABLE_CORAL.get()) {
            String path = blockAt.getRegistryName().getPath();
            boolean isDeadCoralBlock = path.startsWith("dead_") && path.endsWith("coral_block");
            boolean isDeadCoralFan = path.startsWith("dead_") && path.endsWith("coral_fan");
            boolean isDeadCoralPlant = path.startsWith("dead_") && path.endsWith("coral");

            if (isDeadCoralBlock || isDeadCoralFan || isDeadCoralPlant) {
                world.playEvent(Constants.WorldEvents.BONEMEAL_PARTICLES, pos, 0);

                if (RANDOM.nextFloat() < 0.45F) {
                    List<BlockState> aliveCorals = new ArrayList<>();
                    for (Block b : ForgeRegistries.BLOCKS) {
                        String name = b.getRegistryName().getPath();

                        // Coral Blocks
                        if (isDeadCoralBlock) {
                            if ((name.endsWith("coral_block")
                                    || isAoABlockCoral(name))
                                    && !name.startsWith("dead_")) {
                                aliveCorals.add(b.getDefaultState());
                            }
                        }

                        // Coral Fans
                        if (isDeadCoralFan
                                && name.endsWith("coral_fan")
                                && !name.startsWith("dead_")) {
                            aliveCorals.add(b.getDefaultState());
                        }

                        // Coral Plants
                        if (isDeadCoralPlant
                                && name.endsWith("coral")
                                && !isAoABlockCoral(name)
                                && !name.startsWith("dead_")) {
                            aliveCorals.add(b.getDefaultState());
                        }
                    }

                    // apply per-case blacklist (Coral)
                    if (!aliveCorals.isEmpty() && BlacklistConfig.CORAL_BLACKLIST.get() != null) {
                        aliveCorals.removeIf(state -> stateIsBlacklisted(state, BlacklistConfig.CORAL_BLACKLIST.get()));
                    }

                    if (!aliveCorals.isEmpty()) {
                        BlockState chosen = aliveCorals.get(RANDOM.nextInt(aliveCorals.size()));
                        world.setBlockState(pos, chosen, 3);

                        if (!event.getPlayer().abilities.isCreativeMode) {
                            stack.shrink(1);
                        }
                    }
                }
                event.setCanceled(true);
            }
        }
    }
        // Helper for AoA coral blocks
        private boolean isAoABlockCoral (String name){
            return name.equals("red_coral")
                    || name.equals("yellow_coral")
                    || name.equals("white_coral")
                    || name.equals("blue_coral")
                    || name.equals("green_coral")
                    || name.equals("orange_coral")
                    || name.equals("pink_coral");
        }
    }
