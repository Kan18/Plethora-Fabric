package io.sc3.plethora.integration.scgoodies

import io.sc3.goodies.itemmagnet.ItemMagnetItem
import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.item.ItemStack
import java.util.Locale

class MagnetItemMeta : ItemStackMetaProvider<ItemMagnetItem>(ItemMagnetItem::class.java) {
  override fun getMeta(stack: ItemStack, item: ItemMagnetItem): Map<String, *> {
    val blocked = ItemMagnetItem.stackBlocked(stack)

    val meta = mutableMapOf<String, Any>(
      "magnetLevel" to ItemMagnetItem.stackLevel(stack),
      "magnetRadius" to ItemMagnetItem.stackRadius(stack),
      "magnetEnabled" to ItemMagnetItem.stackEnabled(stack),
      "magnetBlocked" to (blocked != null)
    )

    blocked?.let {
      meta["magnetBlockedReason"] = it.name.lowercase(Locale.ROOT)
    }

    return meta
  }
}
