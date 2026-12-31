package destiny.null_ouroboros.server.datagen.blocksets;

public record StoneBlockSet(String baseName, String textureKey, String recipeSubPath, String fullBlockMaterialItem, int miningTier, boolean isEmissive,
                            boolean includeToStone, boolean includeToCobblestone, String addAtEndOfSingular) implements StoneFamilyBlockSet {
    @Override
    public String variantPath() {
        return baseName;
    }
}