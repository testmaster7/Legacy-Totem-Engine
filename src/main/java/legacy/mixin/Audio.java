package legacy.mixin;

import static legacy.Option.*;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(ClientLevel.class)
abstract class Audio {
  @ModifyArgs(
      method =
          "playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/multiplayer/ClientLevel;playSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZJ)V"))
  private void adjust(Args args) {
    if (MASTER.on() && SOUND.on() && args.get(3) == SoundEvents.TOTEM_USE) {
      args.set(5, MUTE.on() ? 0f : (float) args.get(5) * VOL.f());
      args.set(6, (float) args.get(6) * PITCH.f());
    }
  }
}
