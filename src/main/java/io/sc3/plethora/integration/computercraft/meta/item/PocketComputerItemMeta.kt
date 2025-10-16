package io.sc3.plethora.integration.computercraft.meta.item

import dan200.computercraft.api.pocket.IPocketUpgrade
import dan200.computercraft.api.upgrades.UpgradeData
import dan200.computercraft.shared.pocket.items.PocketComputerItem
import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.component.DataComponentTypes
import net.minecraft.item.ItemStack

class PocketComputerItemMeta : ItemStackMetaProvider<PocketComputerItem>(PocketComputerItem::class.java, "pocket") {
  override fun getMeta(stack: ItemStack, item: PocketComputerItem): Map<String, *> {
    val out: MutableMap<String, Any?> = HashMap(2)

    val colour = stack.get(DataComponentTypes.DYED_COLOR)?.rgb() ?: -1
    if (colour != -1) {
      out["color"] = colour
      out["colour"] = colour
    }

    out["back"] = describeUpgrade(PocketComputerItem.getUpgradeWithData(stack))

    return out
  }

  companion object {
    private fun describeUpgrade(upgradeData: UpgradeData<IPocketUpgrade>?): Map<String, String>? {
      if (upgradeData == null) return null

      val id = upgradeData.holder().getKey().map { it.value }.map { it.toString() }.orElse(null)
      val adjective = upgradeData.upgrade().adjective.string

      val result = mutableMapOf<String, String>()
      if (id != null) result["id"] = id
      if (adjective.isNotEmpty()) result["adjective"] = adjective
      return if (result.isEmpty()) null else result
    }
  }
}
