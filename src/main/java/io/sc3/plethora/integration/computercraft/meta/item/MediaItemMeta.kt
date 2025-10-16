package io.sc3.plethora.integration.computercraft.meta.item

import dan200.computercraft.api.media.MediaLookup
import io.sc3.plethora.api.meta.BasicMetaProvider
import io.sc3.plethora.api.method.IPartialContext
import net.minecraft.item.ItemStack
import net.minecraft.registry.RegistryWrapper
import net.minecraft.world.World

class MediaItemMeta : BasicMetaProvider<ItemStack>() {
  override fun getMeta(target: ItemStack): Map<String, *> = emptyMap<String, Any?>()

  override fun getMeta(context: IPartialContext<ItemStack>): Map<String, *> {
    val stack = context.target
    val media = MediaLookup.get().find(stack, null) ?: return emptyMap<String, Any?>()

    val registries = context.getContext(RegistryWrapper.WrapperLookup::class.java)
      ?: context.getContext(World::class.java)?.registryManager
      ?: return emptyMap<String, Any?>()

    val label = media.getLabel(registries, stack)
    val audio = media.getAudio(registries, stack)

    val info = mutableMapOf<String, Any?>()
    if (!label.isNullOrEmpty()) info["label"] = label

    if (audio != null) {
      audio.getKey().ifPresent { info["recordName"] = it.value.toString() }
      val title = audio.value().description().string
      if (title.isNotEmpty()) info["recordTitle"] = title
    }

    return if (info.isEmpty()) emptyMap<String, Any?>() else mapOf("media" to info)
  }
}
