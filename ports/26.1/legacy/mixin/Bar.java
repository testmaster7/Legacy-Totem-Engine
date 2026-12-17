package legacy.mixin;

import static legacy.Option.*;

import legacy.*;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class Bar {
  @Inject(method = "extractSlot", at = @At("HEAD"))
  private void mark(
      GuiGraphicsExtractor g,
      int x,
      int y,
      DeltaTracker dt,
      Player p,
      ItemStack s,
      int seed,
      CallbackInfo ci) {
    if (Legacy.totem(s)
        && MASTER.on()
        && MARK.on()
        && (s == p.getOffhandItem() ? SHIELD : HUD).on()) Marks.draw(g, x, y);
  }
}
