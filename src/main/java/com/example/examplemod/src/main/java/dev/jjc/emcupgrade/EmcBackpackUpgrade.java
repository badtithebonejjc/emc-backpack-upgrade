package dev.jjc.emcupgrade;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(EmcBackpackUpgrade.MOD_ID)
public class EmcBackpackUpgrade {
    public static final String MOD_ID = "emcbackpackupgrade";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);

    public static final DeferredHolder<Item, EmcRestockUpgradeItem> EMC_RESTOCK_UPGRADE =
            ITEMS.register("emc_restock_upgrade", EmcRestockUpgradeItem::new);

    public EmcBackpackUpgrade(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(EMC_RESTOCK_UPGRADE.get());
            }
        });
    }
}
