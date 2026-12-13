package com.ominouscaves.mixin;

import com.ominouscaves.OminousCavesMod;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityFlightMixin extends Entity {

    @Shadow public abstract boolean isFallFlying();

    protected LivingEntityFlightMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "updateFallFlying", at = @At("HEAD"), cancellable = true)
    private void ominouscaves$keepDimensionFlight(CallbackInfo ci) {
        if ((Object) this instanceof Player player && player.level().dimension().equals(OminousCavesMod.OMINOUS_CAVES_KEY)) {
            if (this.isFallFlying() && !this.onGround() && !this.isPassenger() && !player.hasEffect(MobEffects.LEVITATION)) {
                if (!this.level().isClientSide) {
                    this.setSharedFlag(7, true);
                }
                ci.cancel();
            }
        }
    }
}