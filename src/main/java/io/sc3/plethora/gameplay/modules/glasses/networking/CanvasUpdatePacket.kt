package io.sc3.plethora.gameplay.modules.glasses.networking

import io.sc3.library.networking.ScLibraryPacket
import io.sc3.plethora.Plethora.ModId
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasHandler
import io.sc3.plethora.gameplay.modules.glasses.objects.BaseObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.read
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.write
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload

data class CanvasUpdatePacket(
  var canvasId: Int = 0,
  var changed: MutableList<BaseObject> = mutableListOf(),
  var removed: IntArray = IntArray(0)
): ScLibraryPacket() {
  override fun getId(): CustomPayload.Id<CanvasUpdatePacket> = ID

  override fun onClientReceive(ctx: ClientPlayNetworking.Context) {
    val client = ctx.client()
    client.execute {
      val canvas = CanvasHandler.getClient(canvasId) ?: return@execute
      synchronized(canvas) {
        changed.sortedWith(BaseObject.SORTING_ORDER).forEach(canvas::updateObject)
        removed.forEach(canvas::remove)
      }
    }
  }

  override fun onServerReceive(ctx: ServerPlayNetworking.Context) {}

  fun encode(buf: RegistryByteBuf) {
    buf.writeInt(canvasId)
    buf.writeCollection(changed, ::write)
    buf.writeIntArray(removed)
  }

  companion object {
    @JvmField
    val ID = CustomPayload.Id<CanvasUpdatePacket>(ModId("canvas_update"))

    @JvmField
    val CODEC: PacketCodec<RegistryByteBuf, CanvasUpdatePacket> = PacketCodec.ofStatic<RegistryByteBuf, CanvasUpdatePacket>(
      { buf, packet -> packet.encode(buf) },
      ::read
    )

    @JvmStatic
    fun read(buf: RegistryByteBuf): CanvasUpdatePacket {
      val canvasId = buf.readInt()
      val changed = buf.readCollection({ mutableListOf<BaseObject>() }, ::read)
      val removed = buf.readIntArray()
      changed.sortWith(BaseObject.SORTING_ORDER)
      return CanvasUpdatePacket(canvasId, changed, removed)
    }
  }

  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (javaClass != other?.javaClass) return false

    other as CanvasUpdatePacket

    if (canvasId != other.canvasId) return false
    if (changed != other.changed) return false
    if (!removed.contentEquals(other.removed)) return false

    return true
  }

  override fun hashCode(): Int {
    var result = canvasId
    result = 31 * result + changed.hashCode()
    result = 31 * result + removed.contentHashCode()
    return result
  }
}
