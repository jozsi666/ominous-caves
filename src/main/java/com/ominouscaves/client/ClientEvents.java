package com.ominouscaves.client;

import com.ominouscaves.OminousCavesMod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.util.Random;

@EventBusSubscriber(modid = OminousCavesMod.MODID, value = Dist.CLIENT)
public class ClientEvents {

    private static final Random RANDOM = new Random();

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused() || mc.player == null || mc.level == null) return;
        if (!mc.level.dimension().equals(OminousCavesMod.OMINOUS_CAVES_KEY)) return;

        if (mc.player.input.jumping
                && !mc.player.onGround()
                && !mc.player.isFallFlying()
                && !mc.player.isInWater()
                && !mc.player.getAbilities().flying
                && mc.player.getDeltaMovement().y < -0.05) {
            if (mc.player.tryToStartFallFlying()) {
                mc.player.connection.send(new ServerboundPlayerCommandPacket(
                        mc.player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
            }
        }

        if (mc.player.isFallFlying()) {
            Vec3 vel = mc.player.getDeltaMovement();
            if (mc.options.keyUp.isDown()) {
                Vec3 look = mc.player.getLookAngle();
                vel = vel.add(look.scale(0.15));
            }
            if (mc.options.keyJump.isDown()) {
                vel = vel.add(0.0, 0.14, 0.0);
            }
            if (mc.options.keyShift.isDown()) {
                vel = vel.add(0.0, -0.14, 0.0);
            }
            if (vel.length() > 1.8) {
                vel = vel.normalize().scale(1.8);
            }
            mc.player.setDeltaMovement(vel);
        }

        if (mc.player.tickCount % 300 == 0 && RANDOM.nextFloat() < 0.90F) {
            mc.level.playLocalSound(
                    mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                    SoundEvents.AMBIENT_CAVE.value(),
                    SoundSource.AMBIENT,
                    1.0F, 1.0F, false
            );
        }
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.dimension().equals(OminousCavesMod.OMINOUS_CAVES_KEY)) {
            event.setNearPlaneDistance(2.0F);
            event.setFarPlaneDistance(42.0F);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.dimension().equals(OminousCavesMod.OMINOUS_CAVES_KEY)) {
            event.setRed(0.14F);
            event.setGreen(0.14F);
            event.setBlue(0.15F);
        }
    }
}