package sh.ftp.schipao.schipaoadventure.network

import net.minecraft.network.PacketByteBuf
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.codec.PacketCodecs
import net.minecraft.network.packet.CustomPayload
import net.minecraft.util.Identifier

data class PoaceaVinesPayload(
    val targetEntityId: Int
) : CustomPayload {

    companion object {
        val ID = CustomPayload.Id<PoaceaVinesPayload>(
            Identifier.of("schipaoadventure", "poaceae_vines"),
        )

        val CODEC: PacketCodec<RegistryByteBuf, PoaceaVinesPayload> =
            PacketCodec.tuple(
                PacketCodecs.VAR_INT,
                PoaceaVinesPayload::targetEntityId,
                ::PoaceaVinesPayload
            )
    }

    override fun getId(): CustomPayload.Id<PoaceaVinesPayload> = ID
}