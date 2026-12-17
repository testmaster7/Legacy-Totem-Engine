package legacy.mixin;
import legacy.Legacy;
import static legacy.Option.*;
import net.minecraft.client.player.ItemActivation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemActivation.class)
abstract class Timing {
 @Shadow private int ticks;
 @Shadow private ItemStack item;
 @Inject(method="activate",at=@At("TAIL"))
 private void legacy$duration(CallbackInfo ci){
  if(MASTER.on()&&POP.on()&&Legacy.totem(item))ticks=Math.max(1,Math.round(40*LENGTH.f()/SPEED.f()));
 }
}
