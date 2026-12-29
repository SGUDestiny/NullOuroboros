package destiny.null_ouroboros.server.worldgen;

import destiny.null_ouroboros.server.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.HashMap;
import java.util.Map;

import static destiny.null_ouroboros.server.block.AshPileBlock.LAYER;

public class AshPileFeature extends Feature<NoneFeatureConfiguration> {
    public AshPileFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> featurePlaceContext) {
        WorldGenLevel level = featurePlaceContext.level();
        BlockPos originPos = featurePlaceContext.origin();
        ChunkAccess access = level.getChunk(originPos);

        //Get chunk boundaries
        int minX = access.getPos().getMinBlockX();
        int maxX = access.getPos().getMaxBlockX();
        int minY = access.getMinBuildHeight();
        int maxY = access.getMaxBuildHeight();
        int minZ = access.getPos().getMinBlockZ();
        int maxZ = access.getPos().getMaxBlockZ();

        //Ash block chunk height map
        int[][] localBlockHeights = new int[16][16];

        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        //Cycle through the chunk from top to bottom
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int height = minY;

                //If ash block, record height
                for (int y = maxY; y >= minY; y--) {
                    if (access.getBlockState(mutablePos.set(x, y, z)).is(BlockRegistry.ASH_BLOCK)) {
                        height = y;
                        break;
                    }
                }

                //Record height to the map
                localBlockHeights[x - minX][z - minZ] = height;
            }
        }

        //Place piles on valid ash blocks
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int surfaceY = localBlockHeights[x - minX][z - minZ];

                //Skip ashless surfaces
                if (surfaceY == minY) continue;

                //If no air above ash block, continue
                if (!access.getBlockState(mutablePos.set(x, surfaceY + 1, z)).isAir()) continue;

                //Calculate rolling ash layers for current column
                int ashLayers = calculateLayers(level, localBlockHeights, access, x, z, surfaceY, minY);
                //If ash layers exist, place them on the current spot
                if (ashLayers > 0) {
                    BlockState ashPile = BlockRegistry.ASH_PILE.get().defaultBlockState().setValue(LAYER, ashLayers);

                    access.setBlockState(mutablePos, ashPile, false);
                }
            }
        }

        return false;
    }

    private int calculateLayers(WorldGenLevel level, int[][] localBlockHeights, ChunkAccess homeChunk, int worldX, int worldZ, int currentY, int minY) {
        int SEARCH_RADIUS = 3;
        int closestDistance = Integer.MAX_VALUE;

        Map<Long, Integer> externalHeightCache = new HashMap<>();

        //Search a 9x9 area
        for (int x = -SEARCH_RADIUS; x <= SEARCH_RADIUS; x++) {
            for (int z = -SEARCH_RADIUS; z <= SEARCH_RADIUS; z++) {
                //Skip own cell
                if (x == 0 && z == 0) continue;

                int neighborX = worldX + x;
                int neighborZ = worldZ + z;
                int neighborY;

                int homeMinX = homeChunk.getPos().getMinBlockX();
                int homeMaxX = homeChunk.getPos().getMaxBlockX();
                int homeMinZ = homeChunk.getPos().getMinBlockZ();
                int homeMaxZ = homeChunk.getPos().getMaxBlockZ();

                //Check if neighbor coordinates lie within home chunk, if so, pull height from local block heights
                if (neighborX >= homeMinX && neighborX <= homeMaxX
                        && neighborZ >= homeMinZ && neighborZ <= homeMaxZ) {
                    neighborY = localBlockHeights[neighborX - homeMinX][neighborZ - homeMinZ];
                } else {
                    //Make key by packing two ints into a long
                    long key = ((long) neighborX << 32) | (neighborZ & 0xFFFFFFFFL);

                    //Otherwise pull from cache if exists, or cache it if not
                    if (externalHeightCache.get(key) != null) {
                        neighborY = externalHeightCache.get(key);
                    } else {
                        neighborY = getTopAshHeightInColumn(level, neighborX, neighborZ, minY);

                        externalHeightCache.put(key, neighborY);
                    }
                }

                //If neighbor Y is higher than own Y, check distance
                if (neighborY > currentY) {
                    int distance = Math.max(Math.abs(x), Math.abs(z));

                    if (distance < closestDistance) {
                        closestDistance = distance;

                        //If closest distance is 1, the neighbor is a wall, break
                        if (closestDistance == 1) break;
                    }
                }
            }

            if (closestDistance == 1) break;
        }

        //If closest distance is still max value, then that means no walls were found, return
        if (closestDistance == Integer.MAX_VALUE) return 0;

        //Return ash layers based on distance
        return switch (closestDistance) {
            case 1 -> 6;
            case 2 -> 4;
            case 3 -> 2;
            default -> 0;
        };
    }

    private int getTopAshHeightInColumn(WorldGenLevel level, int x, int z, int minY) {
        //If in unloaded chunk, return early to not fuck shit up
        if (!level.hasChunk(x >> 4, z >> 4)) return minY;

        //Otherwise get chunk
        ChunkAccess access = level.getChunk(x >> 4, z >> 4);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        int maxY = level.getMaxBuildHeight();

        //Find the topmost ash block
        for (int y = maxY; y >= minY; y--) {
            pos.set(x, y, z);

            BlockState state = access.getBlockState(pos);

            //If ash block, return y and quit
            if (state.is(BlockRegistry.ASH_BLOCK.get())) return y;
        }

        //Otherwise fallback to min Y
        return minY;
    }
}
