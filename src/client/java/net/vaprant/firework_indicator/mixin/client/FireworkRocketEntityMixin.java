package net.vaprant.firework_indicator.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Fireworks;
import net.vaprant.firework_indicator.boost.BoostTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityMixin {

    @Unique
    private static final int BASE_FLIGHT_TICK_MULTIPLIER = 10;
    @Unique
    private static final int MINIMUM_FLIGHT_MODIFIER = 1;

    @Shadow
    private int life;

    @Shadow
    private int lifetime;

    @Shadow
    private LivingEntity attachedToEntity;

    @Shadow
    public abstract ItemStack getItem();

    @Inject(method = "tick", at = @At("HEAD"))
    private void trackBoostDuration(CallbackInfo callbackInfo) {
        if (attachedToEntity == null || !attachedToEntity.isFallFlying()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        boolean isLocalPlayer = attachedToEntity.equals(minecraft.player);
        if (!isLocalPlayer) {
            return;
        }

        if (lifetime <= 0) {
            lifetime = calculateBaseLifetimeTicks();
        }

        int remainingTicks = lifetime - life;
        if (remainingTicks > 0) {
            long worldTick = attachedToEntity.level().getGameTime();
            BoostTracker.updateBoost(remainingTicks, lifetime, worldTick);
        }
    }

    @Unique
    private int calculateBaseLifetimeTicks() {
        ItemStack itemStack = getItem();
        int flightModifier = MINIMUM_FLIGHT_MODIFIER;
        
        Fireworks fireworks = itemStack.get(DataComponents.FIREWORKS);
        if (fireworks != null) {
            flightModifier += fireworks.flightDuration();
        }

        return BASE_FLIGHT_TICK_MULTIPLIER * flightModifier;
    }
}
