package legacy.mixin;

import static legacy.Option.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TrackingEmitter.class)
abstract class Emitter {
  @Shadow @Final private Entity entity;
  @Shadow @Final private ParticleOptions particleType;
  @Shadow private int life;
  @Shadow @Final private int lifeTime;

  @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
  private void burst(CallbackInfo ci) {
    if (particleType != ParticleTypes.TOTEM_OF_UNDYING
        || !MASTER.on()
        || !FX.on()
        || !(entity instanceof Player)) return;
    boolean hidden =
        HIDEFX.on()
            || !(entity == Minecraft.getInstance().player ? OWN : OTHERS).on()
            || !COUNT.on()
            || !FS.on()
            || !FA.on();
    int attempts =
        hidden
            ? 0
            : legacy.BurstBudget.take(
                entity.level().getGameTime(),
                (int)
                    (COUNT.f() * 16
                        + java.util.concurrent.ThreadLocalRandom.current().nextFloat()));
    if (attempts == 16 && COUNT.get() == 100 && SX.get() == 100 && SY.get() == 100) return;
    ci.cancel();
    var rng = java.util.concurrent.ThreadLocalRandom.current();
    if (!hidden) {
      int n = attempts;
      for (int i = 0; i < n; i++) {
        double x = rng.nextDouble() * 2 - 1,
            y = rng.nextDouble() * 2 - 1,
            z = rng.nextDouble() * 2 - 1;
        if (x * x + y * y + z * z > 1) continue;
        entity
            .level()
            .addParticle(
                particleType,
                entity.getX(x * .25 * SX.f()),
                entity.getY(.5 + y * .25 * SY.f()),
                entity.getZ(z * .25 * SX.f()),
                x,
                y + .2,
                z);
      }
    }
    if (++life >= lifeTime || hidden) ((Particle) (Object) this).remove();
  }
}
