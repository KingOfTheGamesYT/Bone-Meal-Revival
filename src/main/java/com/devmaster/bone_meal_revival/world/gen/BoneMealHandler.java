package com.devmaster.bone_meal_revival.world.gen;

import com.devmaster.bone_meal_revival.config.BlacklistConfig;
import com.devmaster.bone_meal_revival.util.ModdedTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.Tags;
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
    private static boolean safeIsIn(Block block, TagKey<Block> tag) {
        try {
            return block.defaultBlockState().is(tag);
        } catch (IllegalStateException e) {
            return false; // tag not bound yet or mod missing
        }
    }

    // ---- Blacklist helper ----
    private static boolean stateIsBlacklisted(BlockState state, List<? extends String> blacklist) {
        if (state == null) return false;
        ResourceLocation rl = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return rl != null && blacklist != null && blacklist.contains(rl.toString());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBonemeal(BonemealEvent event) {
        if (!(event.getLevel() instanceof ServerLevel)) return;
        ServerLevel world = (ServerLevel) event.getLevel();
        BlockPos pos = event.getPos();
        Block blockAt = world.getBlockState(pos).getBlock();
        ItemStack stack = event.getStack();

        // ---- CASE 1: DEAD BUSH ----
        if (blockAt == Blocks.DEAD_BUSH && BlacklistConfig.ENABLE_DEAD_BUSH.get()) {
            world.levelEvent(LevelEvent.PARTICLES_PLANT_GROWTH, pos, 0);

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
                    String name = ForgeRegistries.BLOCKS.getKey(b).getPath();
                    boolean inCA = safeIsIn(b, ModdedTags.CA_CRYSTAL_VEGETATION);

                    if (b instanceof BushBlock
                            && !(b instanceof DoublePlantBlock)
                            || b instanceof PipeBlock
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
                            candidates.add(b.defaultBlockState());
                        }
                    }
                    // AoA Plants support
                    if (aoaPlantClass != null && aoaPlantClass.isInstance(b)) {
                        candidates.add(b.defaultBlockState());
                    }
                    if (aoaStackPlantClass != null && aoaStackPlantClass.isInstance(b)) {
                        candidates.add(b.defaultBlockState());
                    }

                    if (BetterEndPlantClass != null && BetterEndPlantClass.isInstance(b)) {
                        candidates.add(b.defaultBlockState());
                    }

                    if (BetterNetherReeds != null && BetterNetherReeds.isInstance(b)) {
                        candidates.add(b.defaultBlockState());
                    }

                    if (BetterNetherPlants != null && BetterNetherPlants.isInstance(b)) {
                        candidates.add(b.defaultBlockState());
                    }
                }

                candidates.add(Blocks.CACTUS.defaultBlockState());
                candidates.add(Blocks.SUGAR_CANE.defaultBlockState());
                candidates.add(Blocks.KELP.defaultBlockState());

                // apply per-case blacklist (Dead Bush)
                if (!candidates.isEmpty() && BlacklistConfig.DEAD_BUSH_BLACKLIST.get() != null) {
                    candidates.removeIf(state -> stateIsBlacklisted(state, BlacklistConfig.DEAD_BUSH_BLACKLIST.get()));
                }

                if (!candidates.isEmpty()) {
                    BlockState chosen = candidates.get(RANDOM.nextInt(candidates.size()));
                    world.setBlock(pos, chosen, 3);

                    if (!event.getEntity().getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                }
            }
            event.setCanceled(true);
        }

        // ---- CASE 2: DIRT ----
        else if (((blockAt.builtInRegistryHolder().is(BlockTags.DIRT) && BlacklistConfig.ENABLE_DIRT.get())
                || ForgeRegistries.BLOCKS.getKey(blockAt).getPath().contains("dirt")
                || ForgeRegistries.BLOCKS.getKey(blockAt).getPath().contains("soil"))
                && !ForgeRegistries.BLOCKS.getKey(blockAt).getPath().contains("grass")
                && !ForgeRegistries.BLOCKS.getKey(blockAt).getPath().contains("glass")
                && !ForgeRegistries.BLOCKS.getKey(blockAt).getPath().contains("crop")
                && !ForgeRegistries.BLOCKS.getKey(blockAt).getPath().contains("moss")
                && !ForgeRegistries.BLOCKS.getKey(blockAt).getPath().contains("podzol")
                && !ForgeRegistries.BLOCKS.getKey(blockAt).getPath().contains("mycelium")
                && !ForgeRegistries.BLOCKS.getKey(blockAt).getPath().contains("skeleton")) {

            world.levelEvent(LevelEvent.PARTICLES_PLANT_GROWTH, pos, 0);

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
                    String name = ForgeRegistries.BLOCKS.getKey(b).getPath();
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
                        overworldGrassTypes.add(b.defaultBlockState());
                    }
                }

                // apply per-case blacklist (Dirt)
                if (!overworldGrassTypes.isEmpty() && BlacklistConfig.DIRT_BLACKLIST.get() != null) {
                    overworldGrassTypes.removeIf(state -> stateIsBlacklisted(state, BlacklistConfig.DIRT_BLACKLIST.get()));
                }

                if (!overworldGrassTypes.isEmpty()) {
                    BlockState chosen = overworldGrassTypes.get(RANDOM.nextInt(overworldGrassTypes.size()));
                    world.setBlock(pos, chosen, 3);

                    if (!event.getEntity().getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                }
            }
            event.setCanceled(true);
        }

        // ---- CASE 3: NETHERRACK ----
        else if (blockAt == Blocks.NETHERRACK && BlacklistConfig.ENABLE_NETHERRACK.get()) {
            world.levelEvent(LevelEvent.PARTICLES_PLANT_GROWTH, pos, 0);

            if (RANDOM.nextFloat() < 0.45F) {
                List<BlockState> netherGrassTypes = new ArrayList<>();
                for (Block b : ForgeRegistries.BLOCKS) {
                    String name = ForgeRegistries.BLOCKS.getKey(b).getPath();
                    boolean isOtherNylium = b.defaultBlockState().is(BlockTags.NYLIUM);
                    boolean isTinkersNylium = safeIsIn(b, ModdedTags.TINKERS_SLIMY_NYLIUM);

                    if (isTinkersNylium) {
                        // ✅ Always allow Tinkers slimy nylium, even if name contains "grass"
                        netherGrassTypes.add(b.defaultBlockState());
                    } else if (isOtherNylium) {
                        // ✅ block "fake" nyliums from other mods
                        if (!name.contains("mycelium")
                                && !name.contains("moss")
                                && !name.contains("grass")) {
                            netherGrassTypes.add(b.defaultBlockState());
                        }
                    }
                }

                // apply per-case blacklist (Netherrack)
                if (!netherGrassTypes.isEmpty() && BlacklistConfig.NETHERRACK_BLACKLIST.get() != null) {
                    netherGrassTypes.removeIf(state -> stateIsBlacklisted(state, BlacklistConfig.NETHERRACK_BLACKLIST.get()));
                }

                if (!netherGrassTypes.isEmpty()) {
                    BlockState chosen = netherGrassTypes.get(RANDOM.nextInt(netherGrassTypes.size()));
                    world.setBlock(pos, chosen, 3);

                    if (!event.getEntity().getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                }
            }

            event.setCanceled(true);
        }

        // ---- CASE 4: SAND / RED SAND ----
        else if ((blockAt == Blocks.SAND || blockAt == Blocks.RED_SAND) && BlacklistConfig.ENABLE_SAND.get()) {
            world.levelEvent(LevelEvent.PARTICLES_PLANT_GROWTH, pos, 0);

            if (RANDOM.nextFloat() < 0.45F) {
                List<BlockState> dirtTypes = new ArrayList<>();
                for (Block b : ForgeRegistries.BLOCKS) {
                    String name = ForgeRegistries.BLOCKS.getKey(b).getPath();

                    if (((b.defaultBlockState().is(BlockTags.DIRT)
                            && !b.equals(Blocks.GRASS_BLOCK)
                            && !b.equals(Blocks.MYCELIUM)
                            && !b.equals(Blocks.PODZOL))
                            || name.contains("dirt")
                            || name.contains("soil"))
                            && !name.contains("grass")
                            && !name.contains("glass")
                            && !name.contains("moss")
                            && !name.contains("crop")
                            && !name.contains("skeleton")) {
                        dirtTypes.add(b.defaultBlockState());
                    }
                }

                // apply per-case blacklist (Sand)
                if (!dirtTypes.isEmpty() && BlacklistConfig.SAND_BLACKLIST.get() != null) {
                    dirtTypes.removeIf(state -> stateIsBlacklisted(state, BlacklistConfig.SAND_BLACKLIST.get()));
                }

                if (!dirtTypes.isEmpty()) {
                    BlockState chosen = dirtTypes.get(RANDOM.nextInt(dirtTypes.size()));
                    world.setBlock(pos, chosen, 3);

                    if (!event.getEntity().getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                }
            }
            event.setCanceled(true);
        }

        // ---- CASE 5: CORALS (blocks, fans, plants) ----
        else if (ForgeRegistries.BLOCKS.getKey(blockAt) != null && BlacklistConfig.ENABLE_CORAL.get()) {
            String path = ForgeRegistries.BLOCKS.getKey(blockAt).getPath();

            boolean isDeadCoralBlock = path.startsWith("dead_") && path.endsWith("coral_block");
            boolean isDeadCoralFan = path.startsWith("dead_") && path.endsWith("coral_fan");
            boolean isDeadCoralPlant = path.startsWith("dead_") && path.endsWith("coral");

            if (isDeadCoralBlock || isDeadCoralFan || isDeadCoralPlant) {
                world.levelEvent(LevelEvent.PARTICLES_PLANT_GROWTH, pos, 0);

                if (RANDOM.nextFloat() < 0.45F) {
                    List<BlockState> aliveCorals = new ArrayList<>();
                    for (Block b : ForgeRegistries.BLOCKS) {
                        String name = ForgeRegistries.BLOCKS.getKey(b).getPath();

                        // Coral Blocks
                        if (isDeadCoralBlock) {
                            if ((name.endsWith("coral_block")
                                    || isAoABlockCoral(name))
                                    && !name.startsWith("dead_")) {
                                aliveCorals.add(b.defaultBlockState());
                            }
                        }

                        // Coral Fans
                        if (isDeadCoralFan
                                && name.endsWith("coral_fan")
                                && !name.startsWith("dead_")) {
                            aliveCorals.add(b.defaultBlockState());
                        }

                        // Coral Plants
                        if (isDeadCoralPlant
                                && name.endsWith("coral")
                                && !isAoABlockCoral(name)
                                && !name.startsWith("dead_")) {
                            aliveCorals.add(b.defaultBlockState());
                        }
                    }

                    // apply per-case blacklist (Coral)
                    if (!aliveCorals.isEmpty() && BlacklistConfig.CORAL_BLACKLIST.get() != null) {
                        aliveCorals.removeIf(state -> stateIsBlacklisted(state, BlacklistConfig.CORAL_BLACKLIST.get()));
                    }

                    if (!aliveCorals.isEmpty()) {
                        BlockState chosen = aliveCorals.get(RANDOM.nextInt(aliveCorals.size()));
                        world.setBlock(pos, chosen, 3);

                        if (!event.getEntity().getAbilities().instabuild) {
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