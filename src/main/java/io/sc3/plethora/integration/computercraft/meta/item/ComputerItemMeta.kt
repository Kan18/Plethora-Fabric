package io.sc3.plethora.integration.computercraft.meta.item

import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.util.DataComponentUtil
import dan200.computercraft.shared.util.NonNegativeId
import io.sc3.plethora.api.meta.BasicMetaProvider
import io.sc3.plethora.gameplay.neural.NeuralComputerHandler
import io.sc3.plethora.gameplay.registry.Registration.ModItems
import io.sc3.plethora.util.ItemStackHelpers
import net.minecraft.item.Item
import net.minecraft.item.ItemStack

class ComputerItemMeta : BasicMetaProvider<ItemStack>() {
  override fun getMeta(target: ItemStack): Map<String, *> {
    val item = target.item
    val family = getFamily(item) ?: return emptyMap<String, Any?>()

    val data = mutableMapOf<String, Any?>()

    val id = getComputerId(item, target)
    if (id >= 0) data["id"] = id

    val label = DataComponentUtil.getCustomName(target)
    if (!label.isNullOrEmpty()) data["label"] = label

    data["family"] = family

    return mapOf("computer" to data)
  }

  private fun getComputerId(item: Item, stack: ItemStack): Int = when (item) {
    ModItems.NEURAL_INTERFACE -> {
      val nbt = ItemStackHelpers.getCustomData(stack)
      if (nbt.contains(NeuralComputerHandler.COMPUTER_ID)) nbt.getInt(NeuralComputerHandler.COMPUTER_ID) else -1
    }
    else -> {
      val idComponent = stack.get(ModRegistry.DataComponents.COMPUTER_ID.get())
      NonNegativeId.getId(idComponent)
    }
  }

  private fun getFamily(item: Item): String? = when (item) {
    ModRegistry.Items.COMPUTER_NORMAL.get(),
    ModRegistry.Items.TURTLE_NORMAL.get(),
    ModRegistry.Items.POCKET_COMPUTER_NORMAL.get() -> "normal"

    ModRegistry.Items.COMPUTER_ADVANCED.get(),
    ModRegistry.Items.TURTLE_ADVANCED.get(),
    ModRegistry.Items.POCKET_COMPUTER_ADVANCED.get(),
    ModItems.NEURAL_INTERFACE -> "advanced"

    ModRegistry.Items.COMPUTER_COMMAND.get() -> "command"
    else -> null
  }
}
