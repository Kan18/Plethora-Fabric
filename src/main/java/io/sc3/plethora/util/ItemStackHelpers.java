package io.sc3.plethora.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

import java.util.function.Consumer;

/**
 * Helpers for working with item-stack custom data in the 1.21 data-component system.
 */
public final class ItemStackHelpers {
    private ItemStackHelpers() {
    }

    /**
     * Apply the provided mutator to the stack's {@link DataComponentTypes#CUSTOM_DATA} component, creating it if needed.
     *
     * @param stack   The stack to update.
     * @param mutator Callback which mutates the backing {@link NbtCompound}.
     */
    public static void updateCustomData(ItemStack stack, Consumer<NbtCompound> mutator) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, mutator::accept);
    }

    /**
     * Fetch a copy of the stack's custom data. Mutations to the returned compound are not reflected back into the stack
     * unless {@link #setCustomData(ItemStack, NbtCompound)} is called.
     *
     * @param stack The stack to inspect.
     * @return A copy of the current custom-data compound, or an empty compound if none exists.
     */
    public static NbtCompound getCustomData(ItemStack stack) {
        var component = stack.get(DataComponentTypes.CUSTOM_DATA);
        return component != null ? component.copyNbt() : new NbtCompound();
    }

    /**
     * Replace the stack's custom data with the provided compound. Passing {@code null} or an empty compound clears the
     * component.
     *
     * @param stack The stack to update.
     * @param nbt   The new custom-data payload, or {@code null} to clear.
     */
    public static void setCustomData(ItemStack stack, NbtCompound nbt) {
        if (nbt == null || nbt.isEmpty()) {
            stack.set(DataComponentTypes.CUSTOM_DATA, null);
        } else {
            stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        }
    }

    /**
     * Check if the stack currently has a custom-data component.
     *
     * @param stack The stack to check.
     * @return {@code true} if custom data is present.
     */
    public static boolean hasCustomData(ItemStack stack) {
        return stack.contains(DataComponentTypes.CUSTOM_DATA);
    }
}
