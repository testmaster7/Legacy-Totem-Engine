package legacy.mixin;

import static legacy.Option.*;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import legacy.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;


import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class Activation {
  @Shadow private ItemStack itemActivationItem;
  @Shadow private int itemActivationTicks;
  @Shadow private float itemActivationOffX, itemActivationOffY;
  @Unique private int legacy$total;
  @Unique private ItemStack legacy$model;
  
  @Unique private int legacy$opacity;

  @Inject(
      method = "tick",
      at = @At("TAIL"))
  private void cleanup(CallbackInfo ci) {
    if (itemActivationItem == null) {
      
      legacy$model = null;
    }
  }

  @Inject(method = "displayItemActivation", at = @At("TAIL"))
  private void start(CallbackInfo ci) {
    legacy$total = 40;
    legacy$model = null;
    
    if (!Legacy.totem(itemActivationItem) || !MASTER.on() || !POP.on()) return;
    itemActivationTicks = legacy$total = Math.max(1, Math.round(40 * LENGTH.f() / SPEED.f()));
    ResourceLocation id = ResourceLocation.tryParse(Config.item());
    if (id != null && BuiltInRegistries.ITEM.containsKey(id)) {
      Item item = BuiltInRegistries.ITEM.get(id);
      if (item != Items.TOTEM_OF_UNDYING && item != Items.AIR)
        legacy$model = item.getDefaultInstance();
    }
  }

  @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
  private void display(net.minecraft.client.gui.GuiGraphics gui, float partial, CallbackInfo ci) {
    if (!Legacy.totem(itemActivationItem) || !MASTER.on() || !POP.on() || legacy$total <= 0) return;
    if (HIDE.on() || !PS.on() || !ALPHA.on()) {
      ci.cancel();
      return;
    }
    if (legacy$total == 40
        && legacy$model == null
        && PS.get() == 100
        && ALPHA.get() == 100
        && !PX.on()
        && !PY.on()
        && SPIN.on()
        && MOVE.on()
        && !LOCK.on()
        && RATE.get() == 100) return;
    ci.cancel();
    Minecraft mc = Minecraft.getInstance();
    float t = Math.clamp(1 - (itemActivationTicks - partial) / legacy$total, 0f, 1f);
    float progress = t * (4 + t * (-13.8f + t * (25.5f + t * (-24.95f + t * 10.25f))));
    float p = (float) Math.PI * progress;
    float drift = MOVE.on() && !LOCK.on() ? .3f * Math.abs((float) Math.sin(2 * p)) : 0;
PoseStack pose=new PoseStack();
    pose.pushPose();
    pose.translate(gui.guiWidth()*(.5f+PX.f()*.5f+drift*itemActivationOffX),gui.guiHeight()*(.5f-PY.f()*.5f+drift*itemActivationOffY),-50);
    float scale=PS.f()*(MOVE.on()?50+175*(float)Math.sin(p):225);
    pose.scale(scale,-scale,scale);
        if (SPIN.on() && RATE.on()) {
      float tilt = 6 * (float) Math.cos(t * 8 * RATE.f());
      pose.mulPose(Axis.YP.rotationDegrees(900 * RATE.f() * (float) Math.sin(p)));
      pose.mulPose(Axis.XP.rotationDegrees(tilt));
      pose.mulPose(Axis.ZP.rotationDegrees(tilt));
    }
gui.drawManaged(()->mc.getItemRenderer().renderStatic(legacy$model==null?itemActivationItem:legacy$model,ItemDisplayContext.FIXED,0xf000f0,OverlayTexture.NO_OVERLAY,pose,legacy.Fade.wrap(gui.bufferSource()),mc.level,0));pose.popPose();}}