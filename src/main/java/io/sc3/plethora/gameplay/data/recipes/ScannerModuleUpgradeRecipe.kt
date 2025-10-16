package io.sc3.plethora.gameplay.data.recipes

import io.sc3.plethora.gameplay.registry.Registration.ModItems.SCANNER_MODULE
import net.minecraft.recipe.SpecialRecipeSerializer
import net.minecraft.recipe.book.CraftingRecipeCategory

class ScannerModuleUpgradeRecipe(
  category: CraftingRecipeCategory
) : LevelableModuleRecipe(category, SCANNER_MODULE) {
  override fun getSerializer() = recipeSerializer

  companion object {
    val recipeSerializer = SpecialRecipeSerializer(::ScannerModuleUpgradeRecipe)
  }
}
