package io.sc3.plethora.gameplay.data.recipes

import io.sc3.plethora.gameplay.modules.LevelableModuleItem
import io.sc3.plethora.util.ItemStackHelpers
import net.minecraft.item.ItemStack
import net.minecraft.item.Items
import net.minecraft.recipe.Ingredient
import net.minecraft.recipe.SpecialCraftingRecipe
import net.minecraft.recipe.book.CraftingRecipeCategory
import net.minecraft.recipe.input.CraftingRecipeInput
import net.minecraft.registry.RegistryWrapper.WrapperLookup
import net.minecraft.util.collection.DefaultedList
import net.minecraft.world.World

abstract class LevelableModuleRecipe(
  category: CraftingRecipeCategory,
  private val module: LevelableModuleItem
) : SpecialCraftingRecipe(category) {
  private val ingredients = DefaultedList.copyOf(
    Ingredient.EMPTY,
    Ingredient.ofItems(module),
    Ingredient.ofItems(Items.NETHER_STAR),
    Ingredient.ofItems(Items.NETHERITE_INGOT)
  )

  override fun craft(input: CraftingRecipeInput, lookup: WrapperLookup): ItemStack {
    val moduleStack = input.stacks.firstOrNull { !it.isEmpty && it.item === module } ?: return ItemStack(module)
    val currentLevel = LevelableModuleItem.getLevel(moduleStack)
    val currentRange = LevelableModuleItem.getEffectiveRange(moduleStack)
    val upgradedRange = LevelableModuleItem.getEffectiveRange(moduleStack, currentLevel + 1)
    if (currentRange == upgradedRange) return ItemStack.EMPTY

    val result = moduleStack.copyWithCount(1)
    ItemStackHelpers.updateCustomData(result) { it.putInt("level", currentLevel + 1) }
    return result
  }

  override fun matches(input: CraftingRecipeInput, world: World): Boolean {
    if (input.stackCount != 3) return false

    var moduleCount = 0
    var starCount = 0
    var ingotCount = 0

    for (stack in input.stacks) {
      if (stack.isEmpty) continue
      when (stack.item) {
        module -> {
          moduleCount++
          if (moduleCount > 1) return false
        }
        Items.NETHER_STAR -> {
          starCount++
          if (starCount > 1) return false
        }
        Items.NETHERITE_INGOT -> {
          ingotCount++
          if (ingotCount > 1) return false
        }
        else -> return false
      }
    }

    return moduleCount == 1 && starCount == 1 && ingotCount == 1
  }

  override fun getResult(lookup: WrapperLookup) = ItemStack(module)

  override fun getIngredients(): DefaultedList<Ingredient> = ingredients

  override fun getGroup() = ""

  override fun fits(width: Int, height: Int) = width * height >= 3

  override fun isIgnoredInRecipeBook() = false
}
