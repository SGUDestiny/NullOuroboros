package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.block.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static destiny.null_ouroboros.server.block.DroplightBlock.LIT;

public class BlockRegistry {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, NullOuroboros.MODID);

    public static final BlockBehaviour.Properties BLACKMETAL_PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundTypeRegistry.BLACKMETAL).requiresCorrectToolForDrops();
    public static final BlockBehaviour.Properties BLACKMETAL_SUPPORT_PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .mapColor(MapColor.COLOR_GRAY).sound(SoundTypeRegistry.BLACKMETAL).requiresCorrectToolForDrops().noOcclusion();
    public static final BlockBehaviour.Properties NONEXISTENCE_PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK)
            .mapColor(MapColor.COLOR_BLACK).sound(SoundType.EMPTY);
    public static final BlockBehaviour.Properties ASH_PILE_PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)
            .mapColor(MapColor.COLOR_LIGHT_GRAY).sound(SoundTypeRegistry.ASH).strength(0.4f).replaceable();
    public static final BlockBehaviour.Properties ASH_PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)
            .mapColor(MapColor.COLOR_LIGHT_GRAY).sound(SoundTypeRegistry.ASH).strength(0.6f);
    public static final BlockBehaviour.Properties TRAMPLED_ASH_PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
            .mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops().strength(1.6f, 6.0f);
    public static final BlockBehaviour.Properties DEBUG_FRACTURE_MAKER_PROPERTIES = BlockBehaviour.Properties.ofFullCopy(Blocks.STRUCTURE_BLOCK)
            .mapColor(MapColor.COLOR_GRAY).sound(SoundTypeRegistry.BLACKMETAL);

    //World
    public static final DeferredHolder<Block, AshPileBlock> ASH_PILE = registerBlock("ash_pile",
            () -> new AshPileBlock(ASH_PILE_PROPERTIES));
    public static final DeferredHolder<Block, AshBlock> ASH_BLOCK = registerBlock("ash_block",
            () -> new AshBlock(ASH_PROPERTIES));
    public static final DeferredHolder<Block, Block> TRAMPLED_ASH = registerBlock("trampled_ash",
            () -> new Block(TRAMPLED_ASH_PROPERTIES));

    //Blackmetal misc
    public static final DeferredHolder<Block, BlackmetalTrussBlock> BLACKMETAL_TRUSS = registerBlock("blackmetal_truss",
            () -> new BlackmetalTrussBlock(BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, DroplightBlock> DROPLIGHT = registerBlock("droplight",
            () -> new DroplightBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
                    .sound(SoundTypeRegistry.BLACKMETAL).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(LIT) ? 15  : 0)));
    public static final DeferredHolder<Block, BrokenDroplightBlock> BROKEN_DROPLIGHT = registerBlock("broken_droplight",
            () -> new BrokenDroplightBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
                    .sound(SoundTypeRegistry.BLACKMETAL).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(LIT) ? 10  : 0)));
    public static final DeferredHolder<Block, GenericFloatingBlock> GENERIC_FLOATING_BLOCK = registerBlock("generic_floating_block",
            () -> new GenericFloatingBlock(BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, IndustrialButtonBlock> INDUSTRIAL_BUTTON = registerBlock("industrial_button",
            () -> new IndustrialButtonBlock(BlockSetTypeRegistry.INDUSTRIAL, 1f, 1f, 1f, 1f, 30,
                    BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, IndustrialPressurePlateBlock> INDUSTRIAL_PRESSURE_PLATE = registerBlock("industrial_pressure_plate",
            () -> new IndustrialPressurePlateBlock(BlockSetTypeRegistry.INDUSTRIAL, 1f, 1f, 1f, 1f, 20,
                    BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, IndustrialLeverBlock> INDUSTRIAL_LEVER = registerBlock("industrial_lever",
            () -> new IndustrialLeverBlock(BlockSetTypeRegistry.INDUSTRIAL, 1f, 1f, 1f, 1f,
                    BLACKMETAL_PROPERTIES));

    //Blackmetal plate
    public static final DeferredHolder<Block, Block> BLACKMETAL_PLATE = registerBlock("blackmetal_plate", () -> new Block(BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, StairBlock> BLACKMETAL_PLATE_STAIRS = registerBlock("blackmetal_plate_stairs",
            () -> new StairBlock(BlockRegistry.BLACKMETAL_PLATE.get().defaultBlockState(), BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, SlabBlock> BLACKMETAL_PLATE_SLAB = registerBlock("blackmetal_plate_slab",
            () -> new SlabBlock(BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, WallBlock> BLACKMETAL_PLATE_WALL = registerBlock("blackmetal_plate_wall",
            () -> new WallBlock(BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, GenericButtonBlock> BLACKMETAL_PLATE_BUTTON = registerBlock("blackmetal_plate_button",
            () -> new GenericButtonBlock(BlockSetTypeRegistry.BLACKMETAL, 1f, 1f, 1f, 1f, 30,
                    BLACKMETAL_PROPERTIES.noCollission()));
    public static final DeferredHolder<Block, GenericPressurePlateBlock> BLACKMETAL_PLATE_PRESSURE_PLATE = registerBlock("blackmetal_plate_pressure_plate",
            () -> new GenericPressurePlateBlock(BlockSetTypeRegistry.BLACKMETAL, 1f, 1f, 1f, 1f, 20,
                    BLACKMETAL_PROPERTIES.noCollission()));

    //Blackmetal tiles
    public static final DeferredHolder<Block, Block> BLACKMETAL_TILES = registerBlock("blackmetal_tiles", () -> new Block(BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, StairBlock> BLACKMETAL_TILE_STAIRS = registerBlock("blackmetal_tile_stairs",
            () -> new StairBlock(BlockRegistry.BLACKMETAL_PLATE.get().defaultBlockState(), BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, SlabBlock> BLACKMETAL_TILE_SLAB = registerBlock("blackmetal_tile_slab",
            () -> new SlabBlock(BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, WallBlock> BLACKMETAL_TILE_WALL = registerBlock("blackmetal_tile_wall",
            () -> new WallBlock(BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, GenericButtonBlock> BLACKMETAL_TILE_BUTTON = registerBlock("blackmetal_tile_button",
            () -> new GenericButtonBlock(BlockSetTypeRegistry.BLACKMETAL, 1f, 1f, 1f, 1f, 30,
                    BLACKMETAL_PROPERTIES.noCollission()));
    public static final DeferredHolder<Block, GenericPressurePlateBlock> BLACKMETAL_TILE_PRESSURE_PLATE = registerBlock("blackmetal_tile_pressure_plate",
            () -> new GenericPressurePlateBlock(BlockSetTypeRegistry.BLACKMETAL, 1f, 1f, 1f, 1f, 20,
                    BLACKMETAL_PROPERTIES.noCollission()));

    //Blackmetal support
    public static final DeferredHolder<Block, Block> BLACKMETAL_SUPPORT = registerBlock("blackmetal_support",
            () -> new Block(BLACKMETAL_SUPPORT_PROPERTIES));
    public static final DeferredHolder<Block, StairBlock> BLACKMETAL_SUPPORT_STAIRS = registerBlock("blackmetal_support_stairs",
            () -> new StairBlock(BlockRegistry.BLACKMETAL_PLATE.get().defaultBlockState(), BLACKMETAL_SUPPORT_PROPERTIES));
    public static final DeferredHolder<Block, SlabBlock> BLACKMETAL_SUPPORT_SLAB = registerBlock("blackmetal_support_slab",
            () -> new SlabBlock(BLACKMETAL_SUPPORT_PROPERTIES));
    public static final DeferredHolder<Block, WallBlock> BLACKMETAL_SUPPORT_WALL = registerBlock("blackmetal_support_wall",
            () -> new WallBlock(BLACKMETAL_SUPPORT_PROPERTIES));
    public static final DeferredHolder<Block, GenericButtonBlock> BLACKMETAL_SUPPORT_BUTTON = registerBlock("blackmetal_support_button",
            () -> new GenericButtonBlock(BlockSetTypeRegistry.BLACKMETAL, 1f, 1f, 1f, 1f, 30,
                    BLACKMETAL_SUPPORT_PROPERTIES.noCollission()));
    public static final DeferredHolder<Block, GenericPressurePlateBlock> BLACKMETAL_SUPPORT_PRESSURE_PLATE = registerBlock("blackmetal_support_pressure_plate",
            () -> new GenericPressurePlateBlock(BlockSetTypeRegistry.BLACKMETAL, 1f, 1f, 1f, 1f, 20,
                    BLACKMETAL_SUPPORT_PROPERTIES.noCollission()));

    //Misc
    public static final DeferredHolder<Block, Block> NONEXISTENCE = registerBlock("nonexistence", () -> new Block(NONEXISTENCE_PROPERTIES));

    //Debug
    public static final DeferredHolder<Block, EntropicCascadeFacilitatorBlock> ENTROPIC_CASCADE_FACILITATOR = registerBlock("entropic_cascade_facilitator",
            () -> new EntropicCascadeFacilitatorBlock(BLACKMETAL_PROPERTIES));
    public static final DeferredHolder<Block, DebugFractureMaker> DEBUG_FRACTURE_MAKER = registerBlock("debug_fracture_maker",
            () -> new DebugFractureMaker(DEBUG_FRACTURE_MAKER_PROPERTIES));

    private static <T extends Block> DeferredHolder<Block, T> registerBlock(String name, Supplier<T> block) {
        DeferredHolder<Block, T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);

        return toReturn;
    }

    private static <T extends Block> DeferredHolder<Item, BlockItem> registerBlockItem(String name, Supplier<T> block) {
        return ItemRegistry.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
