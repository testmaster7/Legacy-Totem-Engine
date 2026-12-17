package legacy.mixin;

import static legacy.Option.*;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import legacy.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
abstract class Activation {
@Unique private int legacy$total;
 @Unique private ItemStack legacy$model;
 @Unique private ItemStackRenderState legacy$cached;
 @Unique private int legacy$opacity;
 @Unique private ItemStack legacy$last;
   @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
  private void display(net.minecraft.client.renderer.state.level.PlayerRenderState state,PoseStack pose, float partial, SubmitNodeCollector out, CallbackInfo ci) {
   var act=state.itemActivation;
   if(act==null){legacy$cached=null;legacy$last=null;legacy$model=null;return;}
   var itemActivationItem=act.item;
   int itemActivationTicks=act.ticks;
   float itemActivationOffX=act.offX,itemActivationOffY=act.offY;
   if(legacy$last!=act.item){
    legacy$last=act.item;legacy$cached=null;legacy$model=null;
    legacy$total=Math.max(1,Math.round(40*LENGTH.f()/SPEED.f()));
    Identifier id=Identifier.tryParse(Config.item());
    if(id!=null&&BuiltInRegistries.ITEM.containsKey(id)){
     Item item=BuiltInRegistries.ITEM.getValue(id);
     if(item!=Items.TOTEM_OF_UNDYING&&item!=Items.AIR)legacy$model=item.getDefaultInstance();
    }
   }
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
    float aspect = (float) mc.getWindow().getWidth() / mc.getWindow().getHeight();
    float z = MOVE.on() ? -10 + 9 * (float) Math.sin(p) : -1;
    pose.pushPose();
    pose.translate(
        PX.f() * aspect * (-z) + drift * itemActivationOffX * aspect,
        PY.f() * (-z) + drift * itemActivationOffY,
        z);
    float scale = .8f * PS.f();
    pose.scale(scale, scale, scale);
    if (SPIN.on() && RATE.on()) {
      float tilt = 6 * (float) Math.cos(t * 8 * RATE.f());
      pose.rotate(Axis.YP.rotationDegrees(900 * RATE.f() * (float) Math.sin(p)));
      pose.rotate(Axis.XP.rotationDegrees(tilt));
      pose.rotate(Axis.ZP.rotationDegrees(tilt));
    }
    mc.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
    ItemStackRenderState model = legacy$cached;
    if (model == null || legacy$opacity != ALPHA.get()) {
      model = new ItemStackRenderState();
      mc.getItemModelResolver()
          .updateForTopItem(
              model,
              legacy$model == null ? itemActivationItem : legacy$model,
              ItemDisplayContext.FIXED,
              mc.level,
              null,
              0);
      if (ALPHA.get() < 100) legacy$fade((Layers) (Object) model);
      legacy$cached = model.isAnimated() ? null : model;
      legacy$opacity = ALPHA.get();
    }
    model.submit(pose, out, 0xf000f0, OverlayTexture.NO_OVERLAY, 0);
    pose.popPose();
  }

  @Unique
  private static void legacy$fade(Layers model) {
    for (int i = 0; i < model.legacy$count(); i++) {
      var layer = model.legacy$layers()[i];
var old=((Tints)(Object)layer).legacy$quads();
  if(old==null||old.isEmpty())continue;
  var list=new java.util.ArrayList<>(old.all());
   if(list.isEmpty())continue;
   var colors=layer.tintLayers();
   int n=colors.size();
   colors.add(-1);
   for(int j=0;j<=n;j++){int prev=colors.getInt(j);colors.set(j,(prev&0xffffff)|(Math.round((prev>>>24)*ALPHA.f())<<24));}
   for(int j=0;j<list.size();j++){
    var q=list.get(j);var m=q.materialInfo();int tint=m.isTinted()?m.tintIndex():n;
    var mat=new BakedQuad.MaterialInfo(m.sprite(),m.layer(),Sheets.translucentItemSheet(),m.itemGlintRenderType(),m.itemGlintSpecialRenderType(),tint,m.shadeDirectionOverride(),m.lightEmission());
    list.set(j,new BakedQuad(q.position0(),q.position1(),q.position2(),q.position3(),q.packedUV0(),q.packedUV1(),q.packedUV2(),q.packedUV3(),q.direction(),mat));
   }
   layer.setQuads(new net.minecraft.client.resources.model.geometry.ItemQuads(list,java.util.List.of(),list));}}}