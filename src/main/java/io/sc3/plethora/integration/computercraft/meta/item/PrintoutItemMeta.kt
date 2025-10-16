package io.sc3.plethora.integration.computercraft.meta.item

import dan200.computercraft.shared.ModRegistry
import dan200.computercraft.shared.media.items.PrintoutData
import dan200.computercraft.shared.media.items.PrintoutItem
import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.item.ItemStack

class PrintoutItemMeta : ItemStackMetaProvider<PrintoutItem>(PrintoutItem::class.java, "printout") {
  override fun getMeta(stack: ItemStack, item: PrintoutItem): Map<String, *> {
    val lines: MutableMap<Int, String> = HashMap()
    val data = PrintoutData.getOrEmpty(stack)
    data.lines().forEachIndexed { index, line ->
      lines[index + 1] = line.text()
    }

    val type = when (item) {
      ModRegistry.Items.PRINTED_PAGE.get() -> "page"
      ModRegistry.Items.PRINTED_PAGES.get() -> "pages"
      ModRegistry.Items.PRINTED_BOOK.get() -> "book"
      else -> "unknown"
    }

    return mapOf(
      "type"  to type,
      "title" to data.title(),
      "pages" to data.pages(),
      "lines" to lines
    )
  }
}
