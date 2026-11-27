package panda.birdsnests;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.entrypoints.api.ModInitializer;
import net.ornithemc.osl.items.api.ItemEvents;
import net.ornithemc.osl.items.api.ItemRegistry;

/** Server-safe common entrypoint and the nest item's registry holder. */
public final class BirdsNests implements ModInitializer {
    public static final String MODID = "birdsnests";
    public static final String NAME = "Bird's Nests";
    public static final String VERSION = "2.1.0";
    public static final Identifier LOOT_TABLE = new Identifier(MODID, "nest_loot");

    public static NestConfig config;
    public static ItemNest nest;

    @Override
    public void init() {
        config = NestConfig.load(FabricLoader.getInstance().getConfigDir());
        BuiltInLootTables.register(LOOT_TABLE);
        ItemEvents.REGISTER_ITEMS.register(() -> {
            nest = ItemRegistry.register(NamespacedIdentifiers.from(MODID, "birdsnest"),
                    (ItemNest) new ItemNest().setMaxStackSize(config.allowStacking ? 64 : 1));
        });
    }
}
