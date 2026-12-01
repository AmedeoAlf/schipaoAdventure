package sh.ftp.schipao.schipaoadventure.playerclasses

import net.minecraft.entity.LivingEntity
import net.minecraft.entity.attribute.EntityAttributes
import net.minecraft.entity.effect.StatusEffectInstance
import net.minecraft.entity.effect.StatusEffects
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.network.packet.s2c.play.PositionFlag
import net.minecraft.server.world.ServerWorld
import net.minecraft.text.Text
import net.minecraft.util.math.Vec3d
import sh.ftp.schipao.schipaoadventure.setPlayerScale
import java.util.UUID

object Poaceae :PlayerClass("Poaceae", PlayerClassInt.POACEAE) {

    /*
    Passive - Regen
    Passive - Speed

    Secondary - Vines
    */


    private val vinesCooldowns = mutableMapOf<UUID, Int>()

    fun vines(player: PlayerEntity, target: LivingEntity): Boolean {
        val uuid = player.uuid

        if ((vinesCooldowns[uuid] ?: 0) > 0) return false

        target.addStatusEffect(
            StatusEffectInstance(
                StatusEffects.SLOWNESS,
                60,
                255,
                false,
                false,
                false
            )
        )

        target.addStatusEffect(
            StatusEffectInstance(
                StatusEffects.BLINDNESS,
                60,
                0,
                false,
                false,
                false
            )
        )

        vinesCooldowns[uuid] = 60
        return true
    }

    fun update(player: PlayerEntity){
        player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH)?.baseValue = 20.0
        setPlayerScale(player, 1.0)

        player.addStatusEffect(
            StatusEffectInstance(
                StatusEffects.REGENERATION,
                20,
                0,
                false,
                false,
                false
            )
        )
        player.addStatusEffect(
            StatusEffectInstance(
                StatusEffects.SPEED,
                20,
                1,
                false,
                false,
                false
            )
        )

        val cooldown = vinesCooldowns[player.uuid] ?: 0
        if (cooldown > 0)
            vinesCooldowns[player.uuid] = cooldown - 1
        else
            vinesCooldowns.remove(player.uuid)

    }
}