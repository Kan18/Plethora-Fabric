package io.sc3.plethora.integration.computercraft.meta.item

import dan200.computercraft.api.turtle.ITurtleUpgrade
import dan200.computercraft.api.turtle.TurtleSide
import dan200.computercraft.api.upgrades.UpgradeData
import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.turtle.items.TurtleItem
import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.component.DataComponentTypes
import net.minecraft.item.ItemStack
import java.util.Locale

class TurtleItemMeta : ItemStackMetaProvider<TurtleItem>(TurtleItem::class.java, "turtle") {
  override fun getMeta(stack: ItemStack, item: TurtleItem): Map<String, *> {
    val out: MutableMap<String, Any?> = HashMap()

    stack.get(DataComponentTypes.DYED_COLOR)?.let {
      val colour = it.rgb()
      out["color"] = colour
      out["colour"] = colour
    }

    out["fuel"] = stack.get(ModRegistry.DataComponents.FUEL.get()) ?: 0

    out["left"] = getUpgrade(TurtleItem.getUpgradeWithData(stack, TurtleSide.LEFT))
    out["right"] = getUpgrade(TurtleItem.getUpgradeWithData(stack, TurtleSide.RIGHT))

    return out
  }

  companion object {
    fun getUpgrade(upgrade: UpgradeData<ITurtleUpgrade>?): Map<String, String>? {
      if (upgrade == null) return null

      val holder = upgrade.holder()
      val id = holder.getKey().map { it.value }.map { it.toString() }.orElse(null) ?: return null
      val adjective = upgrade.upgrade().adjective.string
      val type = upgrade.upgrade().upgradeType.name.lowercase(Locale.ROOT)

      return mapOf(
        "id" to id,
        "adjective" to adjective,
        "type" to type
      )
    }
  }
}
