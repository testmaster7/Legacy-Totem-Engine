package legacy.mixin;

import static legacy.Option.*;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import legacy.Legacy;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class Hands {
  @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 3)
  private float equip(
      float height,
      net.minecraft.client.renderer.state.level.PlayerRenderState playerState,net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState hands,
      float partial,
      float pitch,
      InteractionHand hand,
      float swing,
      ItemStack stack,
      float original,
      PoseStack pose,
      SubmitNodeCollector out,
      int light) {
    return MASTER.on() && HAND.on() && EQUIP.on() && Legacy.totem(stack) ? 0 : height;
  }

  @Inject(
      method = "submitArmWithItem",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
  private void transform(
      net.minecraft.client.renderer.state.level.PlayerRenderState playerState,net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState hands,
      float partial,
      float pitch,
      InteractionHand hand,
      float swing,
      ItemStack stack,
      float equip,
      PoseStack pose,
      SubmitNodeCollector out,
      int light,
      CallbackInfo ci) {
    if (!Legacy.totem(stack) || !MASTER.on() || !HAND.on()) return;
    boolean main = hand == InteractionHand.MAIN_HAND;
    pose.translate(main ? MX.f() : OX.f(), main ? MY.f() : OY.f(), main ? MZ.f() : OZ.f());
    if (RX.on()) pose.rotate(Axis.XP.rotationDegrees(RX.get()));
    if (RY.on()) pose.rotate(Axis.YP.rotationDegrees(RY.get()));
    if (RZ.on()) pose.rotate(Axis.ZP.rotationDegrees(RZ.get()));
    float s = main || SYNC.on() ? MAIN.f() : OFF.f();
    if (SIZE.on() && s != 1) pose.scale(s, s, s);
  }
}
