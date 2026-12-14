package sh.ftp.schipao.schipaoadventure.payloads

import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.packet.CustomPayload
import net.minecraft.util.Identifier

data class AquaBubblesPayload(
    val unused: Int = 0
) : CustomPayload {

    override fun getId() = ID

    companion object {
        val ID = CustomPayload.Id<AquaBubblesPayload>(
            Identifier.of("schipaoadventure", "aqua_bubbles")
        )

        val CODEC: PacketCodec<RegistryByteBuf, AquaBubblesPayload> =
            PacketCodec.unit(AquaBubblesPayload())
    }
}
