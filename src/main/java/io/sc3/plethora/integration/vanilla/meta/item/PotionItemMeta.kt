package io.sc3.plethora.integration.vanilla.meta.item

import io.sc3.plethora.api.meta.ItemStackMetaProvider
import net.minecraft.component.DataComponentTypes
import net.minecraft.component.type.PotionContentsComponent
import net.minecraft.item.ItemStack
import net.minecraft.item.LingeringPotionItem
import net.minecraft.item.PotionItem
import net.minecraft.item.SplashPotionItem
import net.minecraft.registry.Registries

object PotionItemMeta : ItemStackMetaProvider<PotionItem>(PotionItem::class.java) {
  override fun getMeta(stack: ItemStack, item: PotionItem): MutableMap<String, *> {
    val contents = stack.get(DataComponentTypes.POTION_CONTENTS) ?: PotionContentsComponent.DEFAULT
    val potionEntry = contents.potion.orElse(null)

    val data = mutableMapOf<String, Any>(
      "potionType" to when (item) {
        is LingeringPotionItem -> "lingering"
        is SplashPotionItem    -> "splash"
        else                   -> "normal"
      },
      "splash" to (item is SplashPotionItem)
    )

    potionEntry?.let { data["potion"] = Registries.POTION.getId(it.value()).toString() }

    val effects = contents.effects.toList()
    if (effects.isNotEmpty()) {
      data["effects"] = effects.map { effect ->
        val type = effect.effectType.value()
        mapOf(
          "duration"  to if (effect.isInfinite) -1 else effect.duration / 20,
          "amplifier" to effect.amplifier,
          "name"      to type.name.string,
          "instant"   to type.isInstant,
          "color"     to type.color
        )
      }
    }

    return data
  }
}
