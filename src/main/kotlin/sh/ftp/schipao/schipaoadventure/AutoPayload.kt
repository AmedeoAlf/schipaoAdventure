package sh.ftp.schipao.schipaoadventure

import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.codec.PacketCodecs
import net.minecraft.network.packet.CustomPayload
import net.minecraft.util.Identifier
import sh.ftp.schipao.schipaoadventure.SchipaoAdventure.MOD_ID
import kotlin.reflect.KMutableProperty
import kotlin.reflect.full.memberProperties
import net.minecraft.nbt.NbtCompound
import kotlin.also
import kotlin.reflect.KClass
import kotlin.reflect.full.primaryConstructor

fun <T : CustomPayload> genID(name: String) = CustomPayload.Id<T>(Identifier.of(MOD_ID, name))
fun <T : CustomPayload> genCodec(clazz: KClass<T>) = PacketCodec.tuple(PacketCodecs.NBT_COMPOUND, { it: T ->
    NbtCompound().also { nbt ->
        for (member in clazz.memberProperties) {
            nbt.put(
                member.name, member.get(it)?.toNbtElement(member.returnType.arguments)
            )
        }
    }
}, { nbt: NbtCompound ->
    clazz.primaryConstructor!!.call().apply {
        for (member in clazz.memberProperties) {
            if (member !is KMutableProperty<*>) continue
            member.setter.call(this, nbt.get(member.name)!!.toOriginal(member.returnType))
        }
    }
})
