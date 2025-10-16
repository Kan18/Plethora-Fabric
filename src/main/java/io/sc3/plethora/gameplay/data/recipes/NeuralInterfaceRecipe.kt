package io.sc3.plethora.gameplay.data.recipes

import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.pocket.items.PocketComputerItem
import dan200.computercraft.shared.recipe.CustomShapedRecipe
import dan200.computercraft.shared.recipe.ShapedRecipeSpec
import dan200.computercraft.shared.util.DataComponentUtil
import dan200.computercraft.shared.util.NonNegativeId
import io.sc3.plethora.gameplay.neural.NeuralComputerHandler
import io.sc3.plethora.gameplay.neural.NeuralHelpers
import io.sc3.plethora.gameplay.neural.NeuralInterfaceInventory
import io.sc3.plethora.util.ItemStackHelpers
import net.minecraft.item.ItemStack
import net.minecraft.recipe.RecipeSerializer
import net.minecraft.recipe.input.CraftingRecipeInput
import net.minecraft.registry.RegistryWrapper.WrapperLookup

class NeuralInterfaceRecipe(
  spec: ShapedRecipeSpec
) : CustomShapedRecipe(spec) {
  override fun craft(input: CraftingRecipeInput, lookup: WrapperLookup): ItemStack {
    val result = super.craft(input, lookup)
    if (result.isEmpty) return result

    val pocket = input.stacks.firstOrNull { !it.isEmpty && it.item is PocketComputerItem } ?: return result

    DataComponentUtil.getCustomName(pocket)?.let { DataComponentUtil.setCustomName(result, it) }

    val computerId = NonNegativeId.getId(pocket.get(ModRegistry.DataComponents.COMPUTER_ID.get()))
    if (computerId >= 0) {
      ItemStackHelpers.updateCustomData(result) { it.putInt(NeuralComputerHandler.COMPUTER_ID, computerId) }
    }

    PocketComputerItem.getUpgradeWithData(pocket)?.let { upgrade ->
      val upgradeStack = upgrade.upgradeItem
      if (!upgradeStack.isEmpty && NeuralHelpers.isItemValid(NeuralHelpers.BACK, upgradeStack, lookup)) {
        val neuralInv = NeuralInterfaceInventory(result)
        neuralInv.setStack(NeuralHelpers.BACK, upgradeStack)
      }
    }

    return result
  }

  override fun getSerializer(): RecipeSerializer<out CustomShapedRecipe> = Serializer

  companion object {
    val Serializer: RecipeSerializer<NeuralInterfaceRecipe> = CustomShapedRecipe.serialiser(::NeuralInterfaceRecipe)
  }
}
