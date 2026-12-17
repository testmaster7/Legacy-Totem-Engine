package legacy.mixin;

import static legacy.Option.*;

import legacy.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class Slots {
  @Inject(
      method = "extractSlot",
      at = {
        @At(
            value = "INVOKE",
            target =
                "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"),
        @At(
            value = "INVOKE",
            target =
                "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fakeItem(Lnet/minecraft/world/item/ItemStack;III)V")
      })
  private void mark(GuiGraphicsExtractor g, Slot s, int mx, int my, CallbackInfo ci) {
    if (!Legacy.totem(s.getItem()) || !MASTER.on() || !MARK.on() || !s.isActive()) return;
    Object screen = this;
    int index = s.getContainerSlot();
    var location =
        screen instanceof CreativeModeInventoryScreen
            ? CREATIVE
            : s.container instanceof Inventory
                ? (index == 40 ? SHIELD : index < 9 ? BAR : INV)
                : screen instanceof ShulkerBoxScreen
                    ? BOX
                    : screen instanceof ContainerScreen c
                            && c.getTitle()
                                .getString()
                                .equals(
                                    net.minecraft.network.chat.Component.translatable(
                                            "container.enderchest")
                                        .getString())
                        ? ENDER
                        : CHEST;
    if (location.on()) Marks.draw(g, s.x, s.y);
  }
}
