package destiny.null_ouroboros.server.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import destiny.null_ouroboros.server.datagen.blocksets.BricksBlockSet;
import destiny.null_ouroboros.server.datagen.blocksets.StoneBlockSet;
import destiny.null_ouroboros.server.datagen.blocksets.StoneFamilyBlockSet;
import destiny.null_ouroboros.server.datagen.blocksets.WoodBlockSet;
import destiny.null_ouroboros.server.datagen.blockstates.BlockSetWoodDoorBlockStates;
import destiny.null_ouroboros.server.datagen.blockstates.BlockSetStoneBlockStates;
import destiny.null_ouroboros.server.datagen.blockstates.BlockSetWoodBlockStates;
import destiny.null_ouroboros.server.datagen.models.BlockSetStoneModels;
import destiny.null_ouroboros.server.datagen.models.BlockSetWoodModels;
import destiny.null_ouroboros.server.registry.BlockSetRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.io.IOException;
import java.nio.file.Path;

import static destiny.null_ouroboros.NullOuroboros.MODID;

@OnlyIn(Dist.CLIENT)
public class BlockSetClientProvider {
    public BlockSetClientProvider() {
    }

    public static void run(Path mainResourcesRoot) throws IOException {
        for (StoneBlockSet stoneSet : BlockSetRegistry.STONE_BLOCKSETS) {
            createStoneFamily(mainResourcesRoot, stoneSet);
        }
        for (BricksBlockSet brickSet : BlockSetRegistry.BRICKS_BLOCKSETS) {
            createStoneFamily(mainResourcesRoot, brickSet);
        }
        for (WoodBlockSet woodSet : BlockSetRegistry.WOOD_BLOCKSETS) {
            createWoodFamily(mainResourcesRoot, woodSet);
        }
    }

    public static void createStoneFamily(Path root, StoneFamilyBlockSet stoneSet) throws IOException {
        String textureKey = stoneSet.textureKey();
        String baseName = stoneSet.baseName();
        boolean isEmissive = stoneSet.isEmissive();
        String addAtEndOfSingular = stoneSet.addAtEndOfSingular();

        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + baseName + addAtEndOfSingular + ".json", BlockSetStoneBlockStates.makeFullBlockstate(stoneSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + stoneSet.stairs() + ".json", BlockSetStoneBlockStates.makeStairBlockstate(stoneSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + stoneSet.slab() + ".json", BlockSetStoneBlockStates.makeSlabBlockstate(stoneSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + stoneSet.wall() + ".json", BlockSetStoneBlockStates.makeWallBlockstate(stoneSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + stoneSet.button() + ".json", BlockSetStoneBlockStates.makeButtonBlockstate(stoneSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + stoneSet.pressurePlate() + ".json", BlockSetStoneBlockStates.makePressurePlateBlockstate(stoneSet));

        writeBlock(root, baseName + addAtEndOfSingular, BlockSetStoneModels.makeCubeAll(textureKey, isEmissive));

        writeBlock(root, stoneSet.stairs(), BlockSetStoneModels.makeStairs(textureKey, isEmissive));
        writeBlock(root, stoneSet.stairs() + "_inner", BlockSetStoneModels.makeStairsInner(textureKey, isEmissive));
        writeBlock(root, stoneSet.stairs() + "_outer", BlockSetStoneModels.makeStairsOuter(textureKey, isEmissive));

        writeBlock(root, stoneSet.slab(), BlockSetStoneModels.makeSlab(textureKey, isEmissive));
        writeBlock(root, stoneSet.slab() + "_top", BlockSetStoneModels.makeSlabTop(textureKey, isEmissive));

        writeBlock(root, stoneSet.wall() + "_post", BlockSetStoneModels.makeWallPost(textureKey, isEmissive));
        writeBlock(root, stoneSet.wall() + "_side", BlockSetStoneModels.makeWallSide(textureKey, isEmissive));
        writeBlock(root, stoneSet.wall() + "_side_tall", BlockSetStoneModels.makeWallSideTall(textureKey, isEmissive));
        writeBlock(root, stoneSet.wall() + "_inventory", BlockSetStoneModels.makeWallInventory(textureKey, isEmissive));

        writeBlock(root, stoneSet.button(), BlockSetStoneModels.makeButton(textureKey, isEmissive));
        writeBlock(root, stoneSet.button() + "_inventory", BlockSetStoneModels.makeButtonInventory(textureKey, isEmissive));
        writeBlock(root, stoneSet.button() + "_pressed", BlockSetStoneModels.makeButtonPressed(textureKey, isEmissive));

        writeBlock(root, stoneSet.pressurePlate(), BlockSetStoneModels.makePressurePlateUp(textureKey, isEmissive));
        writeBlock(root, stoneSet.pressurePlate() + "_down", BlockSetStoneModels.makePressurePlateDown(textureKey, isEmissive));

        for (String piece : stoneSet.allPieces()) {
            if (piece.equals(stoneSet.baseName() + addAtEndOfSingular)) {
                JsonObject json = new JsonObject();

                json.addProperty("parent", MODID + ":block/" + stoneSet.baseName() + addAtEndOfSingular);
                BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/models/item/" + stoneSet.baseName() + addAtEndOfSingular + ".json", json);
            } else if (piece.equals(stoneSet.wall())) {
                JsonObject json = new JsonObject();

                json.addProperty("parent", MODID + ":block/" + stoneSet.wall() + "_inventory");
                BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/models/item/" + piece + ".json", json);
            } else if (piece.equals(stoneSet.button())) {
                JsonObject json = new JsonObject();

                json.addProperty("parent", MODID + ":block/" + stoneSet.button() + "_inventory");
                BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/models/item/" + piece + ".json", json);
            } else {
                writeItemParentBlock(root, piece);
            }
        }
    }

    public static void createWoodFamily(Path root, WoodBlockSet woodSet) throws IOException {
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + woodSet.planks() + ".json", BlockSetVanillaWoodReplace.replaceJson(BlockSetWoodBlockStates.PLANKS, woodSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + woodSet.stairs() + ".json", BlockSetStoneBlockStates.makeStairBlockstate(woodSet.stairs()));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + woodSet.slab() + ".json", BlockSetVanillaWoodReplace.replaceJson(BlockSetWoodBlockStates.SLAB, woodSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + woodSet.fence() + ".json", BlockSetVanillaWoodReplace.replaceJson(BlockSetWoodBlockStates.FENCE, woodSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + woodSet.fenceGate() + ".json", BlockSetVanillaWoodReplace.replaceJson(BlockSetWoodBlockStates.FENCE_GATE, woodSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + woodSet.door() + ".json", BlockSetWoodDoorBlockStates.asJson(woodSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + woodSet.trapdoor() + ".json", BlockSetVanillaWoodReplace.replaceJson(BlockSetWoodBlockStates.TRAPDOOR, woodSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + woodSet.button() + ".json", BlockSetVanillaWoodReplace.replaceJson(BlockSetWoodBlockStates.BUTTON, woodSet));
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/blockstates/" + woodSet.pressurePlate() + ".json", BlockSetVanillaWoodReplace.replaceJson(BlockSetWoodBlockStates.PRESSURE_PLATE, woodSet));

        writeBlock(root, woodSet.planks(), BlockSetWoodModels.planks(woodSet));

        writeBlock(root, woodSet.stairs(), BlockSetWoodModels.stairs(woodSet));
        writeBlock(root, woodSet.stairs() + "_inner", BlockSetWoodModels.stairsInner(woodSet));
        writeBlock(root, woodSet.stairs() + "_outer", BlockSetWoodModels.stairsOuter(woodSet));

        writeBlock(root, woodSet.slab(), BlockSetWoodModels.slab(woodSet));
        writeBlock(root, woodSet.slab() + "_top", BlockSetWoodModels.slabTop(woodSet));

        writeBlock(root, woodSet.fence() + "_post", BlockSetWoodModels.fencePost(woodSet));
        writeBlock(root, woodSet.fence() + "_side", BlockSetWoodModels.fenceSide(woodSet));
        writeBlock(root, woodSet.fence() + "_inventory", BlockSetWoodModels.fenceInventory(woodSet));

        writeBlock(root, woodSet.fenceGate(), BlockSetWoodModels.fenceGate(woodSet));
        writeBlock(root, woodSet.fenceGate() + "_open", BlockSetWoodModels.fenceGateOpen(woodSet));
        writeBlock(root, woodSet.fenceGate() + "_wall", BlockSetWoodModels.fenceGateWall(woodSet));
        writeBlock(root, woodSet.fenceGate() + "_wall_open", BlockSetWoodModels.fenceGateWallOpen(woodSet));

        String door = woodSet.door();
        writeBlock(root, door + "_bottom_left", BlockSetWoodModels.doorBottomLeft(woodSet));
        writeBlock(root, door + "_bottom_left_open", BlockSetWoodModels.doorBottomLeftOpen(woodSet));
        writeBlock(root, door + "_bottom_right", BlockSetWoodModels.doorBottomRight(woodSet));
        writeBlock(root, door + "_bottom_right_open", BlockSetWoodModels.doorBottomRightOpen(woodSet));
        writeBlock(root, door + "_top_left", BlockSetWoodModels.doorTopLeft(woodSet));
        writeBlock(root, door + "_top_left_open", BlockSetWoodModels.doorTopLeftOpen(woodSet));
        writeBlock(root, door + "_top_right", BlockSetWoodModels.doorTopRight(woodSet));
        writeBlock(root, door + "_top_right_open", BlockSetWoodModels.doorTopRightOpen(woodSet));

        writeBlock(root, woodSet.trapdoor() + "_bottom", BlockSetWoodModels.trapdoorBottom(woodSet));
        writeBlock(root, woodSet.trapdoor() + "_top", BlockSetWoodModels.trapdoorTop(woodSet));
        writeBlock(root, woodSet.trapdoor() + "_open", BlockSetWoodModels.trapdoorOpen(woodSet));

        writeBlock(root, woodSet.button() + "_inventory", BlockSetWoodModels.buttonInventory(woodSet));
        writeBlock(root, woodSet.button(), BlockSetWoodModels.button(woodSet));
        writeBlock(root, woodSet.button() + "_pressed", BlockSetWoodModels.buttonPressed(woodSet));

        writeBlock(root, woodSet.pressurePlate(), BlockSetWoodModels.pressurePlateUp(woodSet));
        writeBlock(root, woodSet.pressurePlate() + "_down", BlockSetWoodModels.pressurePlateDown(woodSet));

        for (String piece : woodSet.allPieces()) {
            if (piece.equals(woodSet.door())) {
                writeItemDoor(root, woodSet.door());
            } else if (piece.equals(woodSet.fence())) {
                JsonObject json = new JsonObject();

                json.addProperty("parent", MODID + ":block/" + woodSet.fence() + "_inventory");
                BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/models/item/" + woodSet.fence() + ".json", json);
            } else if (piece.equals(woodSet.trapdoor())) {
                JsonObject json = new JsonObject();

                json.addProperty("parent", MODID + ":block/" + woodSet.trapdoor() + "_bottom");
                BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/models/item/" + woodSet.trapdoor() + ".json", json);
            } else if (piece.equals(woodSet.button())) {
                JsonObject json = new JsonObject();

                json.addProperty("parent", MODID + ":block/" + woodSet.button() + "_inventory");
                BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/models/item/" + woodSet.button() + ".json", json);
            } else {
                writeItemParentBlock(root, piece);
            }
        }
    }

    public static void writeBlock(Path root, String name, JsonElement json) throws IOException {
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/models/block/" + name + ".json", json);
    }

    public static void writeItemParentBlock(Path root, String name) throws IOException {
        JsonObject json = new JsonObject();

        json.addProperty("parent", MODID + ":block/" + name);
        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/models/item/" + name + ".json", json);
    }

    public static void writeItemDoor(Path root, String doorName) throws IOException {
        JsonObject json = new JsonObject();

        json.addProperty("parent", "minecraft:item/generated");

        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", MODID + ":item/" + doorName);
        json.add("textures", textures);

        BlockSetJsonIO.writeIfAbsent(root, "assets/" + MODID + "/models/item/" + doorName + ".json", json);
    }
}