package legacy.mixin;

import static legacy.Option.*;

import legacy.Colors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TotemParticle.class)
abstract class Sparks extends SimpleAnimatedParticle {
  protected Sparks(ClientLevel l, SpriteSet sprites) {
    super(l, 0, 0, 0, sprites, 1);
  }

  @Unique private boolean legacy$custom;
  @Unique private boolean legacy$white;

  // The parent selects another atlas frame each tick. Keep only exact white
  // samples on a neutral mask, including translucent whites in mixed palettes.
  @Unique
  private void legacy$refreshWhite() {
    if (!legacy$white) return;
    setColor(0xffffff);
    int frame = Math.min(7, age * 8 / Math.max(1, lifetime + 1));
    TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(Identifier.parse("minecraft:particles"));
    sprite = atlas.getSprite(Identifier.parse("legacy_totem_engine:white_" + frame));
  }

  @Unique private float legacy$alpha, legacy$spin;

  @Inject(method = "<init>", at = @At("RETURN"))
  private void customize(CallbackInfo ci) {
    if (!MASTER.on() || !FX.on()) return;
    if ((!MODE.on() || MODE.get() == 7 && PRESET.get() == 0 && legacy$vanilla())
        && !HIDEFX.on()
        && FS.get() == 100
        && VELOCITY.get() == 100
        && GRAVITY.get() == 100
        && LIFE.get() == 100
        && FA.get() == 100
        && VX.get() == 100
        && VY.get() == 100
        && OUT.get() == 100
        && !JITTER.on()
        && !ROLL.on()
        && COLLIDE.on()
        && !IN.on()
        && OUTFADE.on()
        && !RS.on()
        && !RL.on()) return;
    if (HIDEFX.on() || !FS.on() || !FA.on()) {
      remove();
      return;
    }
    legacy$custom = true;
    float speed = VELOCITY.f() * OUT.f();
    if (JITTER.on()) speed *= 1 + (random.nextFloat() * 2 - 1) * JITTER.f();
    xd *= speed * VX.f();
    zd *= speed * VX.f();
    yd *= speed * VY.f();
    gravity *= GRAVITY.f();
    quadSize *= FS.f() * (RS.on() ? .5f + random.nextFloat() : 1);
    lifetime =
        Math.max(
            1, Math.round(lifetime * LIFE.f() * (RL.on() ? .6f + random.nextFloat() * .8f : 1)));
    hasPhysics = COLLIDE.on();
    if (ROLL.on()) {
      legacy$spin = .12f * TURN.f();
      if (RANDOMROLL.on()) {
        roll = oRoll = random.nextFloat() * 6.283f;
        legacy$spin *= random.nextBoolean() ? 1 : -1;
      }
    }
    legacy$alpha = FA.f();
    if (MODE.on() && !(MODE.get() == 7 && PRESET.get() == 0 && legacy$vanilla())) {
      int color = Colors.sample();
      setColor(color);
      legacy$white = (color & 0xffffff) == 0xffffff;
      legacy$refreshWhite();
      legacy$alpha *= (color >>> 24) / 255f;
    }
    alpha = IN.on() ? 0 : legacy$alpha;
  }

  @Unique
  private boolean legacy$vanilla() {
    return C1.get() == 0xffffd536
        && C2.get() == 0xff54bd37
        && E1.on()
        && E2.on()
        && !E3.on()
        && !E4.on()
        && !E5.on()
        && !E6.on();
  }

  @Override
  public void tick() {
    super.tick();
    if (!legacy$custom || !MASTER.on() || !FX.on()) return;
    legacy$refreshWhite();
    oRoll = roll;
    roll += legacy$spin;
    float t = age / (float) lifetime;
    alpha =
        legacy$alpha
            * (IN.on() ? Math.min(1, t * 6) : 1)
            * (OUTFADE.on() ? Math.clamp((1 - t) * 2, 0, 1) : 1);
  }
}
