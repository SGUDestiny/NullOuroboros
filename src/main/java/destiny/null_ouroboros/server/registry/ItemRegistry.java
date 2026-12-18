package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.NullOuroboros;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ItemRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, NullOuroboros.MODID);

    //Resources
    public static final DeferredHolder<Item, Item> BLACKMETAL_PANEL = ITEMS.register("blackmetal_panel", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> METALLIC_HYDROGEN_CANISTER = ITEMS.register("metallic_hydrogen_canister",
            () -> new Item(new Item.Properties().stacksTo(1)));

    //Other
    public static final DeferredHolder<Item, Item> IGNITION_KEY = ITEMS.register("ignition_key",
            () -> new Item(new Item.Properties().stacksTo(1)));
}
