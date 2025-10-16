package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.component.DataComponentTypes
import net.minecraft.component.type.WritableBookContentComponent
import net.minecraft.item.ItemStack
import net.minecraft.item.WritableBookItem

object WritableBookItemMeta : ItemStackMetaProvider<WritableBookItem>(WritableBookItem::class.java) {
  override fun getMeta(stack: ItemStack, item: WritableBookItem): Map<String, *> {
    val content = stack.get(DataComponentTypes.WRITABLE_BOOK_CONTENT) ?: WritableBookContentComponent.DEFAULT
    val pages = content.stream(false).toList()
    return mapOf("pages" to pages)
  }
}
