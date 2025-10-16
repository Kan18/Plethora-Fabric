package io.sc3.plethora.gameplay.modules.glasses.networking

import io.sc3.library.networking.ScLibraryPacket
import io.sc3.plethora.Plethora.ModId
import io.sc3.plethora.gameplay.modules.glasses.canvas.CanvasHandler
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload

data class CanvasRemovePacket(var canvasId: Int = 0): ScLibraryPacket() {
  override fun getId(): CustomPayload.Id<CanvasRemovePacket> = ID

  override fun onClientReceive(ctx: ClientPlayNetworking.Context) {
    val client = ctx.client()
    client.execute {
      CanvasHandler.getClient(canvasId)?.let { canvas ->
        CanvasHandler.removeClient(canvas)
      }
    }
  }

  override fun onServerReceive(ctx: ServerPlayNetworking.Context) {}

  fun encode(buf: RegistryByteBuf) {
    buf.writeInt(canvasId)
  }

  companion object {
    @JvmField
    val ID = CustomPayload.Id<CanvasRemovePacket>(ModId("canvas_remove"))

    @JvmField
    val CODEC: PacketCodec<RegistryByteBuf, CanvasRemovePacket> = PacketCodec.ofStatic<RegistryByteBuf, CanvasRemovePacket>(
      { buf, packet -> packet.encode(buf) },
      { buf -> CanvasRemovePacket(buf.readInt()) }
    )
  }
}
