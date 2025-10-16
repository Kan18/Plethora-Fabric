package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.component.DataComponentTypes
import net.minecraft.item.BannerItem
import net.minecraft.item.ItemStack

object BannerItemMeta : ItemStackMetaProvider<BannerItem>(BannerItem::class.java) {
  override fun getMeta(stack: ItemStack, item: BannerItem): Map<String, *> {
    val patterns = stack.get(DataComponentTypes.BANNER_PATTERNS)?.layers() ?: emptyList()

    val banner = patterns.take(6).map { layer ->
      val color = layer.color().getName()
      val patternEntry = layer.pattern()
      val pattern = patternEntry.value()
      val patternId = patternEntry.key.orElse(null)?.value?.toString() ?: pattern.assetId().toString()

      mapOf(
        "id" to patternId,
        "name" to pattern.translationKey(),
        "colour" to color,
        "color" to color
      )
    }

    return mapOf("banner" to banner)
  }
}
