package sh.ftp.schipao.schipaoadventure

import com.mojang.blaze3d.systems.RenderSystem
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.option.KeyBinding
import net.minecraft.client.util.InputUtil
import net.minecraft.text.Text
import net.minecraft.util.Identifier
import org.lwjgl.glfw.GLFW
import sh.ftp.schipao.schipaoadventure.GUI.CustomClassChoiceScreen
import sh.ftp.schipao.schipaoadventure.network.AesDoubleJumpPayload
import sh.ftp.schipao.schipaoadventure.network.AesParticlesPayload
import sh.ftp.schipao.schipaoadventure.network.AesTeleportPayload
import sh.ftp.schipao.schipaoadventure.network.PoaceaVinesPayload
import sh.ftp.schipao.schipaoadventure.particle.AesParticle
import sh.ftp.schipao.schipaoadventure.particle.ModParticles
import sh.ftp.schipao.schipaoadventure.payloads.AesInvisibilityPayload
import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.render.RenderLayer
import sh.ftp.schipao.schipaoadventure.payloads.AquaBubblesPayload

class schipaoAdventureClient :ClientModInitializer {
    companion object {
        fun handlePlayerDataPayload(payload: PlayerDataPayload, ctx: ClientPlayNetworking.Context) {
            val player = ctx.client().player!!
            //player.sendMessage(Text.literal("got ${payload.data}"))
            (player as PlayerData).deserialize(payload.data)
        }

        lateinit var PAKeyBinding: KeyBinding
        lateinit var SAKeyBinding: KeyBinding
        lateinit var TAKeyBinding: KeyBinding
    }

    private var coolDowns = mutableMapOf(
        1 to 0,
        2 to 0,
        3 to 0
    )

    private var opened = false
    var wasJumpPressed = false
    var wasOnGround = false

    override fun onInitializeClient() {

        ClientPlayNetworking.registerGlobalReceiver(PlayerDataPayload.ID, schipaoAdventureClient::handlePlayerDataPayload)

        ParticleFactoryRegistry.getInstance().register(ModParticles.AES_PARTICLE, AesParticle::Factory)
        ParticleFactoryRegistry.getInstance().register(ModParticles.AES_PARTICLE_2, AesParticle::Factory)
        ParticleFactoryRegistry.getInstance().register(ModParticles.AES_PARTICLE_3,AesParticle::Factory)

        PAKeyBinding = KeyBindingHelper.registerKeyBinding(
            KeyBinding(
                "Primary Ability",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "SchipaoAdventure"
            )
        )

        SAKeyBinding = KeyBindingHelper.registerKeyBinding(
            KeyBinding(
                "Secondary Ability",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "SchipaoAdventure"
            )
        )

        TAKeyBinding = KeyBindingHelper.registerKeyBinding(
            KeyBinding(
                "Third Ability",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                "SchipaoAdventure"
            )
        )

        // Particles
        ClientPlayNetworking.registerGlobalReceiver(
            AesParticlesPayload.ID
        ) { _, context ->
            context.client().execute {

                val player = context.client().player
                    ?: return@execute

                repeat(15) {

                    val offsetX = (Math.random() - 0.5) * 0.4
                    val offsetY = Math.random() * 0.8
                    val offsetZ = (Math.random() - 0.5) * 0.4

                    player.clientWorld.addParticle(
                        ModParticles.AES_PARTICLE,
                        player.x + offsetX,
                        player.y + offsetY,
                        player.z + offsetZ,
                        0.0,
                        0.02,
                        0.0
                    )

                    player.clientWorld.addParticle(
                        ModParticles.AES_PARTICLE_2,
                        player.x + offsetX,
                        player.y + offsetY,
                        player.z + offsetZ,
                        0.0,
                        0.02,
                        0.0
                    )

                    player.clientWorld.addParticle(
                        ModParticles.AES_PARTICLE_3,
                        player.x + offsetX,
                        player.y + offsetY,
                        player.z + offsetZ,
                        0.0,
                        0.02,
                        0.0
                    )
                }
            }
        }

        ClientTickEvents.END_CLIENT_TICK.register { client ->
            val player = client.player ?: return@register
            val data = player as PlayerData

            // Class selection
            if (!opened && data.playerClass == -1) {
                coolDowns[1]=0
                coolDowns[2]=0
                coolDowns[3]=0

                client.setScreen(
                    CustomClassChoiceScreen(
                        Text.literal("Choose Class")
                    ) {
                        opened = false
                    }
                )
                opened = true
            }

            // Aes passive
            val jumpPressed = client.options.jumpKey.isPressed
            val justPressed = jumpPressed && !wasJumpPressed

            if (
                justPressed &&
                !wasOnGround &&
                data.playerClass == 1
            )
                ClientPlayNetworking.send(AesDoubleJumpPayload())

            wasJumpPressed = jumpPressed
            wasOnGround = player.isOnGround

            // Cooldowns
            if ((coolDowns[1] ?: 0) > 0) {
                coolDowns[1] = ((coolDowns[1] ?: 0) - 1).coerceAtLeast(0)
                player.sendMessage(Text.literal(""+coolDowns[1]), false)
            }
            if ((coolDowns[2] ?: 0) > 0) {
                coolDowns[2] = ((coolDowns[2] ?: 0) - 1).coerceAtLeast(0)
                player.sendMessage(Text.literal(""+coolDowns[2]), false)
            }
            if ((coolDowns[3] ?: 0) > 0) {
                coolDowns[3] = ((coolDowns[3] ?: 0) - 1).coerceAtLeast(0)
                player.sendMessage(Text.literal(""+coolDowns[3]), false)
            }

            // Primary abilities
            if (PAKeyBinding.wasPressed() && (coolDowns[1] ?: 0) <= 0) {
                val used = when (data.playerClass) {
                    0 -> {
                        val target = getTargetEntity()
                        if (target != null) {
                            ClientPlayNetworking.send(PoaceaVinesPayload(target.id))
                            true
                        } else false
                    }
                    1 -> {
                        val target = getTargetEntity()
                        if (target != null) {
                            ClientPlayNetworking.send(AesTeleportPayload(target.id))
                            true
                        } else false
                    }
                    2 -> {
                        ClientPlayNetworking.send(AquaBubblesPayload())
                        true
                    }
                    3 -> false // Fire Fist

                    else -> false
                }

                if (used) {
                    coolDowns[1] = 200
                }
            }

            // Secondary abilities
            if(SAKeyBinding.wasPressed() && (coolDowns[2] ?: 0) <= 0){
                when(data.playerClass) {
                    0 -> true // Leaf Tornado (Small Damage blind+slowness)
                    1 -> ClientPlayNetworking.send(AesInvisibilityPayload())
                    2 -> true // Water Shield
                    3 -> true // Fire Chain (Gets Target Closer to you DocR4t Anchor)
                }
                coolDowns[2] = 200
            }

            // Third abilities (Transformations maybe)
            if(TAKeyBinding.wasPressed() && (coolDowns[3] ?: 0) <= 0){
                when(data.playerClass) {
                    0 -> true
                    1 -> true
                    2 -> true
                    3 -> true // Berserk Mode (for all classes?) ?
                }
                coolDowns[3] = 200
            }
        }

        // HUD Ability Icons
        HudRenderCallback.EVENT.register { drawContext, tickCounter ->
            val client = MinecraftClient.getInstance()
            val player = client.player ?: return@register
            val data = player as PlayerData

            if (client.options.hudHidden) return@register

            val I = Identifier.of(
                SchipaoAdventure.MOD_ID,
                "textures/gui/abilities/i-0.png"
            )
            val II = Identifier.of(
                SchipaoAdventure.MOD_ID,
                "textures/gui/abilities/ii-0.png"
            )
//            val III = Identifier.of(
//                SchipaoAdventure.MOD_ID,
//                "textures//abilities/iii-${data.playerClass}.png"
//            )

            val startY = drawContext.scaledWindowHeight / 2 - 42
            val startX = drawContext.scaledWindowWidth - 34

            drawAbility(
                drawContext, I,
                startX, startY,
                coolDowns[1] ?: 0
            )

            drawAbility(
                drawContext, II,
                startX, startY + 28,
                coolDowns[2] ?: 0
            )

//            drawAbility(
//                drawContext, III,
//                startX, startY + 56,
//                coolDowns[3] ?: 0
//            )
        }
    }

    private fun drawAbility(
        context: DrawContext,
        texture: Identifier,
        x: Int,
        y: Int,
        cooldown: Int
    ) {
        context.drawTexture(
            texture,
            x, y,
            0f, 0f,
            24, 24,
            24, 24
        )

        val overlay = Identifier.of(
            SchipaoAdventure.MOD_ID,
            "textures/gui/abilities/overlay.png"
        )

        if (cooldown > 0) {
            // trasparancy not wokring
            context.drawTexture(
                overlay,
                x, y,
                0f, 0f,
                24, 24,
                24, 24
            )
        }
    }
}