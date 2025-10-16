package io.sc3.plethora.gameplay.data.recipes

import io.sc3.plethora.gameplay.registry.Registration.ModItems.SENSOR_MODULE
import net.minecraft.recipe.SpecialRecipeSerializer
import net.minecraft.recipe.book.CraftingRecipeCategory

class SensorModuleUpgradeRecipe(
  category: CraftingRecipeCategory
) : LevelableModuleRecipe(category, SENSOR_MODULE) {
  override fun getSerializer() = recipeSerializer

  companion object {
    val recipeSerializer = SpecialRecipeSerializer(::SensorModuleUpgradeRecipe)
  }
}
