package matteroverdrive.init;

import net.minecraft.resources.ResourceKey;

import net.minecraft.world.level.block.sounds.BlockSoundSet;

import net.minecraft.world.level.block.sounds.BlockSoundSets;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import matteroverdrive.block.ForceGlassBlock;
import matteroverdrive.platform.BlockEntry;
import matteroverdrive.platform.ItemEntry;

/**
 * 1.7.10 BlockDecorative and friends (phase 7a): the decorative tab's blocks with their hardness, harvest level and
 * resistance. "Rotated" blocks became pillars (their vertical metadata variant), the colored tritanium plate one block
 * per dye colour; force glass is the 1.7.10 tritanium glass.
 */
public final class MODecorative {
    public static final List<BlockEntry<? extends Block>> ALL = new ArrayList<>();
    public static final List<BlockEntry<Block>> COLORED_PLATES = new ArrayList<>();

    public static final BlockEntry<Block> STRIPES = metal("decorative_stripes", 5, 8, MapColor.COLOR_YELLOW);
    public static final BlockEntry<Block> COILS = metal("decorative_coils", 5, 8, MapColor.COLOR_ORANGE);
    public static final BlockEntry<Block> CLEAN = metal("decorative_clean", 5, 8, MapColor.COLOR_GRAY);
    public static final BlockEntry<Block> VENT_DARK = metal("decorative_vent_dark", 5, 8, MapColor.COLOR_GRAY);
    public static final BlockEntry<Block> VENT_BRIGHT = metal("decorative_vent_bright", 5, 8, MapColor.COLOR_LIGHT_GRAY);
    public static final BlockEntry<Block> HOLO_MATRIX = metal("decorative_holo_matrix", 3, 4, MapColor.COLOR_GRAY);
    public static final BlockEntry<Block> TRITANIUM_PLATE = metal("decorative_tritanium_plate", 10, 10, MapColor.COLOR_GRAY);
    public static final BlockEntry<Block> CARBON_FIBER_PLATE = metal("decorative_carbon_fiber_plate", 10, 12, MapColor.COLOR_BLACK);
    public static final BlockEntry<RotatedPillarBlock> MATTER_TUBE = add(MOBlocks.BLOCKS.registerBlock("decorative_matter_tube", RotatedPillarBlock::new,
            MOBlocks.props(p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(3, 4).sound(BlockSoundSets.GLASS).noOcclusion().requiresCorrectToolForDrops())));
    public static final BlockEntry<RotatedPillarBlock> BEAMS = pillar("decorative_beams", 8, 8, MapColor.COLOR_BLACK);
    public static final BlockEntry<Block> FLOOR_TILES = clay("decorative_floor_tiles", MapColor.SAND);
    public static final BlockEntry<Block> FLOOR_TILES_GREEN = clay("decorative_floor_tiles_green", MapColor.COLOR_GREEN);
    public static final BlockEntry<Block> FLOOR_NOISE = clay("decorative_floor_noise", MapColor.STONE);
    public static final BlockEntry<Block> TRITANIUM_PLATE_STRIPE = metal("decorative_tritanium_plate_stripe", 10, 10, MapColor.COLOR_GRAY);
    public static final BlockEntry<Block> FLOOR_TILE_WHITE = clay("decorative_floor_tile_white", MapColor.QUARTZ);
    public static final BlockEntry<Block> WHITE_PLATE = metal("decorative_white_plate", 8, 8, MapColor.SNOW);
    public static final BlockEntry<RotatedPillarBlock> SEPARATOR = pillar("decorative_separator", 8, 8, MapColor.COLOR_GRAY);
    public static final BlockEntry<Block> TRITANIUM_LAMP = add(MOBlocks.BLOCKS.registerSimpleBlock("decorative_tritanium_lamp",
            MOBlocks.props(p -> p.mapColor(MapColor.ICE).strength(2, 4).sound(BlockSoundSets.METAL).requiresCorrectToolForDrops().lightLevel(s -> 15))));
    public static final BlockEntry<Block> ENGINE_EXHAUST_PLASMA = add(MOBlocks.BLOCKS.registerSimpleBlock("decorative_engine_exhaust_plasma",
            MOBlocks.props(p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1, 1).sound(BlockSoundSets.WOOL).lightLevel(s -> 15))));
    public static final BlockEntry<ForceGlassBlock> FORCE_GLASS = add(MOBlocks.BLOCKS.registerBlock("force_glass", ForceGlassBlock::new,
            MOBlocks.props(p -> p.mapColor(MapColor.NONE).strength(40, 6).sound(BlockSoundSets.GLASS).noOcclusion()
                    .isValidSpawn((s, l, pos, type) -> false).isRedstoneConductor((s, l, pos) -> false)
                    .isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos, box) -> false))));

    static {
        for (DyeColor color : DyeColor.values()) {
            BlockEntry<Block> plate = metal("decorative_tritanium_plate_" + color.getName(), 10, 10, MapColor.DYE_TO_DEFAULT_COLOR.pick(color));
            COLORED_PLATES.add(plate);
        }
    }

    public static final List<ItemEntry<BlockItem>> ITEMS = items();

    private static List<ItemEntry<BlockItem>> items() {
        List<ItemEntry<BlockItem>> items = new ArrayList<>();
        for (BlockEntry<? extends Block> block : ALL) {
            ItemEntry<BlockItem> item = MOItems.ITEMS.registerSimpleBlockItem(block.getId().getPath(), block);
            MOItems.TAB_ORDER.add(item);
            items.add(item);
        }
        return items;
    }

    private static <B extends Block> BlockEntry<B> add(BlockEntry<B> block) {
        ALL.add(block);
        return block;
    }

    /** 1.7.10 Material.iron, pickaxe level 1. */
    private static BlockEntry<Block> metal(String id, float hardness, float resistance, MapColor color) {
        return add(MOBlocks.BLOCKS.registerSimpleBlock(id, MOBlocks.props(p -> props(p, hardness, resistance, color, BlockSoundSets.METAL))));
    }

    private static BlockEntry<RotatedPillarBlock> pillar(String id, float hardness, float resistance, MapColor color) {
        return add(MOBlocks.BLOCKS.registerBlock(id, RotatedPillarBlock::new, MOBlocks.props(p -> props(p, hardness, resistance, color, BlockSoundSets.METAL))));
    }

    /** 1.7.10 Material.clay floors: 4/4, any pickaxe. */
    private static BlockEntry<Block> clay(String id, MapColor color) {
        return add(MOBlocks.BLOCKS.registerSimpleBlock(id, MOBlocks.props(p -> props(p, 4, 4, color, BlockSoundSets.STONE))));
    }

    private static BlockBehaviour.Properties props(BlockBehaviour.Properties p, float hardness, float resistance, MapColor color, ResourceKey<BlockSoundSet> sound) {
        return p.mapColor(color).strength(hardness, resistance).sound(sound).requiresCorrectToolForDrops();
    }

    /** Called from the mod constructor so the registrations happen before the registries freeze. */
    public static void init() {}

    private MODecorative() {}
}
