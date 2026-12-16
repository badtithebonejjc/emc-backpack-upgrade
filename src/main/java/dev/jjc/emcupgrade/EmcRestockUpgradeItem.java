package dev.jjc.emcupgrade;

import java.math.BigInteger;
import java.util.List;
import java.util.function.Consumer;

import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.capabilities.PECapabilities;
import moze_intel.projecte.api.proxy.IEMCProxy;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;

public class EmcRestockUpgradeItem extends UpgradeItemBase<EmcRestockUpgradeItem.Wrapper> {
    public static final UpgradeType<Wrapper> TYPE = new UpgradeType<>(Wrapper::new);

    public EmcRestockUpgradeItem() {
        super(Config.SERVER.maxUpgradesPerStorage);
    }

    @Override
    public UpgradeType<Wrapper> getType() {
        return TYPE;
    }

    @Override
    public List<IUpgradeItem.UpgradeConflictDefinition> getUpgradeConflicts() {
        return List.of();
    }

    public static class Wrapper extends UpgradeWrapperBase<Wrapper, EmcRestockUpgradeItem> implements ITickableUpgrade {
        private final IStorageWrapper storage;

        public Wrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
            super(storageWrapper, upgrade, upgradeSaveHandler);
            this.storage = storageWrapper;
        }

        @Override
        public boolean hideSettingsTab() {
            return true;
        }

        @Override
        public boolean canBeDisabled() {
            return false;
        }

        @Override
        public void tick(Entity entity, Level level, BlockPos pos) {
            if (level.isClientSide() || !(entity instanceof ServerPlayer player)) {
                return;
            }
            if (level.getGameTime() % 20 != 0) {
                return;
            }
            IKnowledgeProvider knowledge = player.getCapability(PECapabilities.KNOWLEDGE_CAPABILITY);
            if (knowledge == null) {
                return;
            }
            InventoryHandler inventory = storage.getInventoryHandler();
            IEMCProxy proxy = IEMCProxy.INSTANCE;
            BigInteger emc = knowledge.getEmc();
            boolean changed = false;

            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack.isEmpty() || stack.getMaxStackSize() <= 1 || stack.isDamaged()) {
                    continue;
                }
                int missing = stack.getMaxStackSize() - stack.getCount();
                if (missing <= 0 || !knowledge.hasKnowledge(stack) || !proxy.hasValue(stack)) {
                    continue;
                }
                long value = proxy.getValue(stack);
                if (value <= 0) {
                    continue;
                }
                int amount = emc.divide(BigInteger.valueOf(value)).min(BigInteger.valueOf(missing)).intValue();
                if (amount <= 0) {
                    continue;
                }
                ItemStack remainder = inventory.insertItemOnlyToSlot(slot, stack.copyWithCount(amount), false);
                int inserted = amount - remainder.getCount();
                if (inserted > 0) {
                    emc = emc.subtract(BigInteger.valueOf(value).multiply(BigInteger.valueOf(inserted)));
                    changed = true;
                }
            }

            if (changed) {
                knowledge.setEmc(emc);
                knowledge.syncEmc(player);
            }
        }
    }
}
