package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.component.DataComponentTypes
import net.minecraft.component.type.WrittenBookContentComponent
import net.minecraft.item.ItemStack
import net.minecraft.item.WrittenBookItem

object WrittenBookItemMeta : ItemStackMetaProvider<WrittenBookItem>(WrittenBookItem::class.java) {
  override fun getMeta(stack: ItemStack, item: WrittenBookItem): Map<String, *> {
    val content = stack.get(DataComponentTypes.WRITTEN_BOOK_CONTENT) ?: WrittenBookContentComponent.DEFAULT
    val pages = content.getPages(false).map { it.string }

    return mapOf(
      "generation" to content.generation,
      "author" to content.author,
      "pages" to pages,
      "opened" to content.resolved
    )
  }
}
