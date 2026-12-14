package sh.ftp.schipao.schipaoadventure.network

import net.minecraft.network.packet.CustomPayload
import sh.ftp.schipao.schipaoadventure.genID
data class PoaceaVinesPayload(val targetEntityId: Int) : CustomPayload {
    companion object {
        val ID = genID<PoaceaVinesPayload>("poacea_vines")
    }
    override fun getId() = ID
}