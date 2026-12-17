package destiny.null_ouroboros.server.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import destiny.null_ouroboros.server.datagen.blocksets.BricksBlockset;
import destiny.null_ouroboros.server.datagen.blocksets.StoneBlockset;
import destiny.null_ouroboros.server.datagen.blocksets.StoneFamilyBlockset;
import destiny.null_ouroboros.server.datagen.blocksets.WoodBlockset;
import destiny.null_ouroboros.server.registry.BlocksetRegistry;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static destiny.null_ouroboros.NullOuroboros.MODID;

public class BlocksetServerProvider {
    public BlocksetServerProvider() {
    }

    public static void run(Path mainResourcesRoot) throws IOException {
        for (StoneBlockset stoneSet : BlocksetRegistry.STONE_BLOCKSETS) {
            createStoneFamilyRecipesAndLootTables(mainResourcesRoot, stoneSet);
        }
        for (BricksBlockset bricksSet : BlocksetRegistry.BRICKS_BLOCKSETS) {
            createStoneFamilyRecipesAndLootTables(mainResourcesRoot, bricksSet);
        }
        for (WoodBlockset woodSet : BlocksetRegistry.WOOD_BLOCKSETS) {
            createWoodFamilyRecipesAndLootTables(mainResourcesRoot, woodSet);
        }
        
        mergeAllBlocksetTags(mainResourcesRoot);
    }

    public static void mergeAllBlocksetTags(Path root) throws IOException {
        String tagsBlockFolder = minecraftTagsBlockFolder();
        String forgeTagsBlockFolder = forgeTagsBlockFolder();

        for (StoneBlockset stoneSet : BlocksetRegistry.STONE_BLOCKSETS) {
            mergeStoneFamilyTags(root, stoneSet, tagsBlockFolder, forgeTagsBlockFolder);
        }
        for (BricksBlockset bricksSet : BlocksetRegistry.BRICKS_BLOCKSETS) {
            mergeStoneFamilyTags(root, bricksSet, tagsBlockFolder, forgeTagsBlockFolder);
        }
        for (WoodBlockset woodSet : BlocksetRegistry.WOOD_BLOCKSETS) {
            mergeWoodTags(root, woodSet, tagsBlockFolder);
        }
    }

    public static List<String> blockIds(Iterable<String> names) {
        List<String> out = new ArrayList<>();

        for (String name : names) {
            out.add(MODID + ":" + name);
        }

        return out;
    }

    public static String minecraftTagsBlockFolder() {
        return "data/minecraft/tags/block/";
    }

    public static String forgeTagsBlockFolder() {
        return "data/forge/tags/block/";
    }

    public static void mergeStoneFamilyTags(Path root, StoneFamilyBlockset stoneSet, String tagsBlockFolder, String forgeTagsBlockFolder) throws IOException {
        List<String> allIds = blockIds(stoneSet.allPieces());

        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "mineable/pickaxe.json", allIds);

        String needsTier = switch (stoneSet.miningTier()) {
            case 1 -> tagsBlockFolder + "needs_stone_tool.json";
            case 2 -> tagsBlockFolder + "needs_iron_tool.json";
            case 3 -> tagsBlockFolder + "needs_diamond_tool.json";

            default -> null;
        };

        if (needsTier != null) {
            BlocksetJsonIO.mergeTagBlockAndItem(root, needsTier, allIds);
        }

        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "stairs.json", List.of(MODID + ":" + stoneSet.stairs()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "slabs.json", List.of(MODID + ":" + stoneSet.slab()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "walls.json", List.of(MODID + ":" + stoneSet.wall()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "stone_buttons.json", List.of(MODID + ":" + stoneSet.button()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "stone_pressure_plates.json", List.of(MODID + ":" + stoneSet.pressurePlate()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "buttons.json", List.of(MODID + ":" + stoneSet.button()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "pressure_plates.json", List.of(MODID + ":" + stoneSet.pressurePlate()));

        String baseId = MODID + ":" + stoneSet.baseName();
        if (stoneSet.includeToStone()) {
            BlocksetJsonIO.mergeTagBlockAndItem(root, forgeTagsBlockFolder + "stone.json", List.of(baseId));
            BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "stone.json", List.of(baseId));
        }

        if (stoneSet.includeToCobblestone()) {
            BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "cobblestone.json", List.of(baseId));
            BlocksetJsonIO.mergeTagBlockAndItem(root, forgeTagsBlockFolder + "cobblestone.json", List.of(baseId));
        }
    }

    public static void mergeWoodTags(Path root, WoodBlockset woodSet, String tagsBlockFolder) throws IOException {
        List<String> all = blockIds(woodSet.allPieces());

        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "mineable/axe.json", all);
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "planks.json", List.of(MODID + ":" + woodSet.planks()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "wooden_stairs.json", List.of(MODID + ":" + woodSet.stairs()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "wooden_slabs.json", List.of(MODID + ":" + woodSet.slab()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "wooden_fences.json", List.of(MODID + ":" + woodSet.fence()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "fences.json", List.of(MODID + ":" + woodSet.fence()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "fence_gates.json", List.of(MODID + ":" + woodSet.fenceGate()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "wooden_doors.json", List.of(MODID + ":" + woodSet.door()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "doors.json", List.of(MODID + ":" + woodSet.door()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "wooden_trapdoors.json", List.of(MODID + ":" + woodSet.trapdoor()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "trapdoors.json", List.of(MODID + ":" + woodSet.trapdoor()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "wooden_buttons.json", List.of(MODID + ":" + woodSet.button()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "buttons.json", List.of(MODID + ":" + woodSet.button()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "wooden_pressure_plates.json", List.of(MODID + ":" + woodSet.pressurePlate()));
        BlocksetJsonIO.mergeTagBlockAndItem(root, tagsBlockFolder + "pressure_plates.json", List.of(MODID + ":" + woodSet.pressurePlate()));
    }

    public static String recipeFolder(String recipeSubPath) {
        if (recipeSubPath == null || recipeSubPath.isEmpty()) {
            return "data/" + MODID + "/recipe/";
        }

        return "data/" + MODID + "/recipe/" + recipeSubPath + "/";
    }

    public static String lootTableBlockFolder() {
        return "data/" + MODID + "/loot_table/blocks/";
    }

    public static void createStoneFamilyRecipesAndLootTables(Path root, StoneFamilyBlockset stoneSet) throws IOException {
        String recipesFolder = recipeFolder(stoneSet.recipeSubPath());
        String baseName = stoneSet.baseName();
        String material = MODID + ":" + stoneSet.fullBlockMaterialItem();
        String name = MODID + ":" + baseName;

        if (!stoneSet.fullBlockMaterialItem().isEmpty()) {
            BlocksetJsonIO.writeIfAbsent(root, recipesFolder + baseName + stoneSet.addAtEndOfSingular() + ".json", parseRecipeFullBlock(material, name + stoneSet.addAtEndOfSingular(), 4));
        }
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + stoneSet.stairs() + ".json", parseRecipeStairs(name + stoneSet.addAtEndOfSingular(), MODID + ":" + stoneSet.stairs()));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + stoneSet.slab() + ".json", parseRecipeSlab(name + stoneSet.addAtEndOfSingular(), MODID + ":" + stoneSet.slab()));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + stoneSet.wall() + ".json", parseRecipeWall(name + stoneSet.addAtEndOfSingular(), MODID + ":" + stoneSet.wall()));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + stoneSet.button() + ".json", parseRecipeStoneButton(name + stoneSet.addAtEndOfSingular(), MODID + ":" + stoneSet.button()));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + stoneSet.pressurePlate() + ".json", parseRecipeStonePressurePlate(name + stoneSet.addAtEndOfSingular(), MODID + ":" + stoneSet.pressurePlate()));

        String lootBase = lootTableBlockFolder();
        BlocksetJsonIO.writeIfAbsent(root, lootBase + baseName + stoneSet.addAtEndOfSingular() + ".json", parseLootSimpleBlock(MODID + ":" + baseName + stoneSet.addAtEndOfSingular()));
        BlocksetJsonIO.writeIfAbsent(root, lootBase + stoneSet.stairs() + ".json", parseLootSimpleBlock(MODID + ":" + stoneSet.stairs()));
        BlocksetJsonIO.writeIfAbsent(root, lootBase + stoneSet.slab() + ".json", parseLootSlab(MODID + ":" + stoneSet.slab()));
        BlocksetJsonIO.writeIfAbsent(root, lootBase + stoneSet.wall() + ".json", parseLootSimpleBlock(MODID + ":" + stoneSet.wall()));
        BlocksetJsonIO.writeIfAbsent(root, lootBase + stoneSet.button() + ".json", parseLootSimpleBlock(MODID + ":" + stoneSet.button()));
        BlocksetJsonIO.writeIfAbsent(root, lootBase + stoneSet.pressurePlate() + ".json", parseLootSimpleBlock(MODID + ":" + stoneSet.pressurePlate()));
    }

    public static void createWoodFamilyRecipesAndLootTables(Path root, WoodBlockset woodSet) throws IOException {
        String recipesFolder = recipeFolder(woodSet.recipeSubPath());
        String plankId = MODID + ":" + woodSet.planks();
        String material = woodSet.fullBlockMaterialItem();

        if (material != null && !material.isEmpty()) {
            BlocksetJsonIO.writeIfAbsent(root, recipesFolder + woodSet.planks() + ".json",
                    parseRecipePlanksFromMaterial(MODID + ":" + material, plankId, 4));
        }

        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + woodSet.stairs() + ".json", parseRecipeWoodStairs(plankId, MODID + ":" + woodSet.stairs()));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + woodSet.slab() + ".json", parseRecipeSlab3(plankId, MODID + ":" + woodSet.slab(), 6));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + woodSet.fence() + ".json", parseRecipeFence(plankId, MODID + ":" + woodSet.fence(), 3));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + woodSet.fenceGate() + ".json", parseRecipeFenceGate(plankId, MODID + ":" + woodSet.fenceGate()));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + woodSet.door() + ".json", parseRecipeDoor(plankId, MODID + ":" + woodSet.door()));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + woodSet.trapdoor() + ".json", parseRecipeTrapdoor(plankId, MODID + ":" + woodSet.trapdoor()));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + woodSet.button() + ".json", parseRecipeWoodButton(plankId, MODID + ":" + woodSet.button()));
        BlocksetJsonIO.writeIfAbsent(root, recipesFolder + woodSet.pressurePlate() + ".json", parseRecipeWoodPressurePlate(plankId, MODID + ":" + woodSet.pressurePlate()));

        String lootBase = lootTableBlockFolder();
        for (String piece : woodSet.allPieces()) {
            String id = MODID + ":" + piece;

            if (piece.equals(woodSet.door())) {
                BlocksetJsonIO.writeIfAbsent(root, lootBase + piece + ".json", parseLootDoor(id));
            } else if (piece.equals(woodSet.slab())) {
                BlocksetJsonIO.writeIfAbsent(root, lootBase + piece + ".json", parseLootSlab(id));
            } else {
                BlocksetJsonIO.writeIfAbsent(root, lootBase + piece + ".json", parseLootSimpleBlock(id));
            }
        }
    }

    public static JsonElement parseRecipePlanksFromMaterial(String materialItem, String plankItem, int count) {
        String j = """
                {
                  "type": "minecraft:crafting_shapeless",
                  "group": "planks",
                  "ingredients": [ { "item": "%MAT%" } ],
                  "result": { "count": %CNT%, "item": "%OUT%" }
                }""".replace("%MAT%", materialItem).replace("%OUT%", plankItem).replace("%CNT%", Integer.toString(count));
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeFullBlock(String material, String result, int count) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "building",
                  "key": { "S": { "item": "%MAT%" } },
                  "pattern": [ "SS", "SS" ],
                  "result": { "count": %CNT%, "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%MAT%", material).replace("%OUT%", result).replace("%CNT%", Integer.toString(count));
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeStairs(String baseItem, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "building",
                  "group": "stone_stairs",
                  "key": { "#": { "item": "%BASE%" } },
                  "pattern": [ "#  ", "## ", "###" ],
                  "result": { "count": 4, "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%BASE%", baseItem).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeWoodStairs(String plankItem, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "building",
                  "group": "wooden_stairs",
                  "key": { "#": { "item": "%PLK%" } },
                  "pattern": [ "#  ", "## ", "###" ],
                  "result": { "count": 4, "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%PLK%", plankItem).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeSlab(String baseItem, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "building",
                  "group": "stone_slab",
                  "key": { "#": { "item": "%BASE%" } },
                  "pattern": [ "###" ],
                  "result": { "count": 6, "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%BASE%", baseItem).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeSlab3(String plankItem, String out, int count) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "building",
                  "group": "wooden_slab",
                  "key": { "#": { "item": "%BASE%" } },
                  "pattern": [ "###" ],
                  "result": { "count": %CNT%, "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%BASE%", plankItem).replace("%OUT%", out).replace("%CNT%", Integer.toString(count));
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeWall(String baseItem, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "misc",
                  "key": { "#": { "item": "%BASE%" } },
                  "pattern": [ "###", "###" ],
                  "result": { "count": 6, "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%BASE%", baseItem).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeStoneButton(String baseItem, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shapeless",
                  "category": "redstone",
                  "group": "stone_button",
                  "ingredients": [ { "item": "%BASE%" } ],
                  "result": { "id": "%OUT%" }
                }""".replace("%BASE%", baseItem).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeStonePressurePlate(String baseItem, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "redstone",
                  "group": "stone_pressure_plate",
                  "key": { "#": { "item": "%BASE%" } },
                  "pattern": [ "##" ],
                  "result": { "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%BASE%", baseItem).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeFence(String plank, String out, int count) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "misc",
                  "group": "wooden_fence",
                  "key": { "#": { "item": "%PLK%" }, "W": { "item": "minecraft:stick" } },
                  "pattern": [ "W#W", "W#W" ],
                  "result": { "count": %CNT%, "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%PLK%", plank).replace("%OUT%", out).replace("%CNT%", Integer.toString(count));
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeFenceGate(String plank, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "redstone",
                  "group": "wooden_fence_gate",
                  "key": { "#": { "item": "%PLK%" }, "W": { "item": "minecraft:stick" } },
                  "pattern": [ "   ", "W#W", "W#W" ],
                  "result": { "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%PLK%", plank).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeDoor(String plank, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "redstone",
                  "group": "wooden_door",
                  "key": { "#": { "item": "%PLK%" } },
                  "pattern": [ "##", "##", "##" ],
                  "result": { "count": 3, "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%PLK%", plank).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeTrapdoor(String plank, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "redstone",
                  "group": "wooden_trapdoor",
                  "key": { "#": { "item": "%PLK%" } },
                  "pattern": [ "###", "###" ],
                  "result": { "count": 2, "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%PLK%", plank).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeWoodButton(String plank, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shapeless",
                  "category": "redstone",
                  "group": "wooden_button",
                  "ingredients": [ { "item": "%PLK%" } ],
                  "result": { "id": "%OUT%" }
                }""".replace("%PLK%", plank).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseRecipeWoodPressurePlate(String plank, String out) {
        String j = """
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "redstone",
                  "group": "wooden_pressure_plate",
                  "key": { "#": { "item": "%PLK%" } },
                  "pattern": [ "##" ],
                  "result": { "id": "%OUT%" },
                  "show_notification": true
                }""".replace("%PLK%", plank).replace("%OUT%", out);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseLootSimpleBlock(String blockItem) {
        String j = """
                {
                  "type": "minecraft:block",
                  "pools": [
                    {
                      "bonus_rolls": 0,
                      "entries": [
                        {
                          "type": "minecraft:item",
                          "functions": [
                            {
                              "add": false,
                              "count": { "type": "minecraft:constant", "value": 1 },
                              "function": "minecraft:set_count"
                            },
                            { "function": "minecraft:explosion_decay" }
                          ],
                          "name": "%ITEM%"
                        }
                      ],
                      "rolls": 1
                    }
                  ]
                }""".replace("%ITEM%", blockItem);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseLootSlab(String slabItem) {
        String block = slabItem.substring(slabItem.indexOf(':') + 1);
        String j = """
                {
                  "type": "minecraft:block",
                  "pools": [
                    {
                      "bonus_rolls": 0,
                      "entries": [
                        {
                          "type": "minecraft:item",
                          "functions": [
                            {
                              "add": false,
                              "conditions": [
                                {
                                  "block": "%MOD%:%BLK%",
                                  "condition": "minecraft:block_state_property",
                                  "properties": { "type": "double" }
                                }
                              ],
                              "count": 2,
                              "function": "minecraft:set_count"
                            },
                            { "function": "minecraft:explosion_decay" }
                          ],
                          "name": "%ITEM%"
                        }
                      ],
                      "rolls": 1
                    }
                  ]
                }""".replace("%MOD%", MODID).replace("%BLK%", block).replace("%ITEM%", slabItem);
        return JsonParser.parseString(j);
    }

    public static JsonElement parseLootDoor(String doorItem) {
        String block = doorItem.substring(doorItem.indexOf(':') + 1);
        String j = """
                {
                  "type": "minecraft:block",
                  "pools": [
                    {
                      "bonus_rolls": 0,
                      "conditions": [ { "condition": "minecraft:survives_explosion" } ],
                      "entries": [
                        {
                          "type": "minecraft:item",
                          "conditions": [
                            {
                              "block": "%MOD%:%BLK%",
                              "condition": "minecraft:block_state_property",
                              "properties": { "half": "lower" }
                            }
                          ],
                          "name": "%ITEM%"
                        }
                      ],
                      "rolls": 1
                    }
                  ]
                }""".replace("%MOD%", MODID).replace("%BLK%", block).replace("%ITEM%", doorItem);
        return JsonParser.parseString(j);
    }
}