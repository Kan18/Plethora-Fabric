package io.sc3.plethora.gameplay.neural;

import io.sc3.plethora.util.ItemStackHelpers;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;

import static io.sc3.plethora.gameplay.neural.NeuralComputerHandler.DIRTY;
import static io.sc3.plethora.gameplay.neural.NeuralHelpers.INV_SIZE;
import static io.sc3.plethora.gameplay.neural.NeuralHelpers.isItemValid;

public class NeuralInterfaceInventory extends SimpleInventory {
    final ItemStack parent;
    private RegistryWrapper.WrapperLookup registries;

    public NeuralInterfaceInventory(ItemStack parent) {
        super(INV_SIZE);

        this.parent = parent;

        // Write the inventory to the CONTAINER component each time the inventory changes.
        addListener(i -> syncContainer());
    }

    @Override
    public void onOpen(PlayerEntity player) {
        super.onOpen(player);
        registries = player.getEntityWorld().getRegistryManager();
        loadContainer();
    }

    @Override
    public void onClose(PlayerEntity player) {
        super.onClose(player);
        syncContainer();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return true;
    }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        return registries != null && isItemValid(slot, stack, registries);
    }

    public DefaultedList<ItemStack> getOwnStacks() {
        return getHeldStacks();
    }

    @Override
    public int getMaxCountPerStack() {
        return 1;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        super.setStack(slot, stack);

        ItemStackHelpers.updateCustomData(parent, nbt -> {
            short dirtyMask = nbt.getShort(DIRTY);
            nbt.putShort(DIRTY, (short) (dirtyMask | (1 << slot)));
        });

        syncContainer();
    }

    private void loadContainer() {
        var container = parent.get(DataComponentTypes.CONTAINER);
        if (container != null) {
            container.copyTo(getOwnStacks());
        } else {
            DefaultedList<ItemStack> stacks = getOwnStacks();
            for (int i = 0; i < stacks.size(); i++) {
                stacks.set(i, ItemStack.EMPTY);
            }
        }
    }

    private void syncContainer() {
        var stacks = getOwnStacks();
        var hasContents = stacks.stream().anyMatch(stack -> !stack.isEmpty());
        if (hasContents) {
            parent.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(stacks));
        } else {
            parent.set(DataComponentTypes.CONTAINER, null);
        }
    }
}
