package io.sc3.plethora.gameplay.modules.glasses.networking

import io.sc3.library.networking.ScLibraryPacket
import io.sc3.plethora.Plethora.ModId
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasClient
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasHandler
import io.sc3.plethora.gameplay.modules.glasses.objects.BaseObject
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.read
import io.sc3.plethora.gameplay.modules.glasses.objects.ObjectRegistry.write
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.client.MinecraftClient
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload

data class CanvasAddPacket(
  var canvasId: Int = 0,
  var objects: Collection<BaseObject> = emptyList()
): ScLibraryPacket() {
  override fun getId(): CustomPayload.Id<CanvasAddPacket> = ID

  override fun onClientReceive(ctx: ClientPlayNetworking.Context) {
    val client = ctx.client()
    client.execute {
      val canvas = CanvasClient(canvasId)
      objects.sortedWith(BaseObject.SORTING_ORDER).forEach(canvas::updateObject)
      CanvasHandler.addClient(canvas)
    }
  }

  override fun onServerReceive(ctx: ServerPlayNetworking.Context) {}

  fun encode(buf: RegistryByteBuf) {
    buf.writeInt(canvasId)
    buf.writeCollection(objects, ::write)
  }

  companion object {
    @JvmField
    val ID = CustomPayload.Id<CanvasAddPacket>(ModId("canvas_add"))

    @JvmField
    val CODEC: PacketCodec<RegistryByteBuf, CanvasAddPacket> = PacketCodec.ofStatic<RegistryByteBuf, CanvasAddPacket>(
      { buf, packet -> packet.encode(buf) },
      ::read
    )

    @JvmStatic
    fun read(buf: RegistryByteBuf): CanvasAddPacket {
      val canvasId = buf.readInt()
      val objects = buf.readCollection({ mutableListOf<BaseObject>() }, ::read)
      objects.sortWith(BaseObject.SORTING_ORDER)
      return CanvasAddPacket(canvasId, objects)
    }
  }
}
