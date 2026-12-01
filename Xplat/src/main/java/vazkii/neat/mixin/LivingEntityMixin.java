package vazkii.neat.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.neat.LivingEntityHealthAccessor;

@Mixin(LivingEntity.class)
public class LivingEntityMixin implements LivingEntityHealthAccessor {
	@Unique
	private boolean neat$healthInitialized;
	@Unique
	private float neat$trackedHealth;
	@Unique
	private float neat$previousHealth;

	@Inject(method = "tick", at = @At("HEAD"))
	private void neat$trackHealthChanges(CallbackInfo ci) {
		neat$updateTrackedHealth();
	}

	@Inject(method = "onSyncedDataUpdated", at = @At("TAIL"))
	private void neat$trackSyncedHealthChanges(EntityDataAccessor<?> accessor, CallbackInfo ci) {
		neat$updateTrackedHealth();
	}

	@Unique
	private void neat$updateTrackedHealth() {
		float currentHealth = ((LivingEntity) (Object) this).getHealth();
		if (!neat$healthInitialized) {
			neat$healthInitialized = true;
			neat$trackedHealth = currentHealth;
			neat$previousHealth = currentHealth;
		} else if (Float.compare(currentHealth, neat$trackedHealth) != 0) {
			neat$previousHealth = neat$trackedHealth;
			neat$trackedHealth = currentHealth;
		}
	}

	@Override
	public float neat$getPreviousHealth() {
		return neat$healthInitialized
				? neat$previousHealth
				: ((LivingEntity) (Object) this).getHealth();
	}
}
