package io.sc3.plethora.gameplay.neural

import dan200.computercraft.api.ComputerCraftAPI
import dan200.computercraft.api.filesystem.Mount
import dan200.computercraft.api.media.IMedia
import dan200.computercraft.shared.config.ConfigSpec
import dan200.computercraft.shared.util.DataComponentUtil
import dev.emi.trinkets.api.SlotReference
import dev.emi.trinkets.api.TrinketItem
import io.sc3.library.Tooltips.addDescLines
import io.sc3.plethora.Plethora.modId
import io.sc3.plethora.gameplay.neural.NeuralComputerHandler.COMPUTER_ID
import io.sc3.plethora.gameplay.neural.NeuralComputerHandler.DIRTY
import io.sc3.plethora.util.ItemStackHelpers
import net.minecraft.entity.LivingEntity
import net.minecraft.item.ItemStack
import net.minecraft.item.Item.TooltipContext
import net.minecraft.server.world.ServerWorld
import net.minecraft.text.Text
import net.minecraft.text.Text.translatable
import net.minecraft.util.Formatting.GRAY
import net.minecraft.item.tooltip.TooltipType
import net.minecraft.registry.RegistryWrapper
import javax.annotation.Nonnull

class NeuralInterfaceItem(settings: Settings?) : TrinketItem(settings), IMedia {
  override fun getTranslationKey() = "item.$modId.neuralInterface"

  override fun appendTooltip(stack: ItemStack, context: TooltipContext, tooltip: MutableList<Text>, type: TooltipType) {
    super.appendTooltip(stack, context, tooltip, type)
    addDescLines(tooltip, getTranslationKey(stack))

    if (type.isAdvanced) {
      val nbt = ItemStackHelpers.getCustomData(stack)
      if (nbt.contains(COMPUTER_ID)) {
        tooltip.add(translatable("gui.plethora.tooltip.computer_id", getComputerID(stack))
          .formatted(GRAY))
      }
    }
  }

  fun getComputerID(@Nonnull stack: ItemStack): Int {
    val nbt = ItemStackHelpers.getCustomData(stack)
    return if (nbt.contains(COMPUTER_ID)) nbt.getInt(COMPUTER_ID) else -1
  }

  override fun getLabel(registries: RegistryWrapper.WrapperLookup, stack: ItemStack): String? =
    DataComponentUtil.getCustomName(stack)

  override fun setLabel(stack: ItemStack, label: String?): Boolean {
    val normalized = label?.takeUnless { it.isEmpty() }
    DataComponentUtil.setCustomName(stack, normalized)
    return true
  }

  override fun createDataMount(@Nonnull stack: ItemStack, @Nonnull world: ServerWorld): Mount? {
    val id = getComputerID(stack)
    return if (id < 0) {
      null
    } else {
      ComputerCraftAPI.createSaveDirMount(world.server, "computer/$id", ConfigSpec.computerSpaceLimit.get().toLong())
    }
  }

  override fun tick(stack: ItemStack, slot: SlotReference, entity: LivingEntity) {
    onUpdate(stack, slot, entity, true)
  }

  companion object {
    private fun onUpdate(stack: ItemStack, slot: SlotReference?, player: LivingEntity, forceActive: Boolean) {
      if (!player.entityWorld.isClient) {
        var dirtyStatus = 0

        // Fetch computer
        val neural = if (forceActive) {
          NeuralComputerHandler.getServer(stack, player, slot!!).also { it.keepAlive() }
        } else {
          NeuralComputerHandler.tryGetServer(stack, player) ?: return
        }

        var dirty = false

        // Sync computer ID
        val newId = neural.id
        ItemStackHelpers.updateCustomData(stack) { data ->
          if (!data.contains(COMPUTER_ID) || data.getInt(COMPUTER_ID) != newId) {
            data.putInt(COMPUTER_ID, newId)
            dirty = true
          }

          dirtyStatus = data.getShort(DIRTY).toInt()
          if (dirtyStatus != 0) {
            data.putShort(DIRTY, 0.toShort())
            dirty = true
          }
        }

        // Sync Label
        val newLabel = neural.label
        val label = DataComponentUtil.getCustomName(stack)
        if (newLabel != label) {
          val normalized = newLabel?.takeUnless { it.isEmpty() }
          DataComponentUtil.setCustomName(stack, normalized)
          dirty = true
        }

        if (neural.update(player, stack, dirtyStatus)) {
          dirty = true
        }

        if (dirty && slot != null) {
          slot.inventory().markDirty()
        }
      }
    }
  }
}
