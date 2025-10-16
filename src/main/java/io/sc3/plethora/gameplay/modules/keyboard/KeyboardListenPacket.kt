package io.sc3.plethora.gameplay.modules.keyboard

import io.sc3.library.networking.ScLibraryPacket
import io.sc3.plethora.Plethora.ModId
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload

data class KeyboardListenPacket(val listening: Boolean) : ScLibraryPacket() {
  override fun getId(): CustomPayload.Id<KeyboardListenPacket> = ID

  override fun onClientReceive(ctx: ClientPlayNetworking.Context) {
    ctx.client().execute {
      ClientKeyListener.listening = listening
    }
  }

  override fun onServerReceive(ctx: ServerPlayNetworking.Context) {}

  fun encode(buf: RegistryByteBuf) {
    buf.writeBoolean(listening)
  }

  companion object {
    @JvmField
    val ID = CustomPayload.Id<KeyboardListenPacket>(ModId("keyboard_listen"))

    @JvmField
    val CODEC: PacketCodec<RegistryByteBuf, KeyboardListenPacket> = PacketCodec.ofStatic<RegistryByteBuf, KeyboardListenPacket>(
      { buf, packet -> packet.encode(buf) },
      { buf -> KeyboardListenPacket(buf.readBoolean()) }
    )
  }
}
