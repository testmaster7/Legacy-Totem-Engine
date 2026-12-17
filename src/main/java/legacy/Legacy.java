package legacy;

import static legacy.Option.*;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.*;
import net.minecraft.world.item.*;

public class Legacy implements ClientModInitializer {
  static KeyMapping key;

  public void onInitializeClient() {
    Config.load(FabricLoader.getInstance().getConfigDir().resolve("legacy-totem-engine.json"));
    key =
        KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.legacy_totem_engine.open", 85, KeyMapping.Category.MISC));
    ClientTickEvents.END_CLIENT_TICK.register(
        mc -> {
          if (Config.deadline != 0 && System.nanoTime() >= Config.deadline) Config.save();
          while (key.consumeClick())
            if (mc.screen == null && mc.player != null) mc.setScreen(new Menu(null));
        });
  }

  public static boolean totem(ItemStack s) {
    return s != null && s.is(Items.TOTEM_OF_UNDYING);
  }

  static void test(Minecraft mc) {
    if (mc.level == null || mc.player == null) return;
    mc.gameRenderer.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING));
    mc.particleEngine.createTrackingEmitter(mc.player, ParticleTypes.TOTEM_OF_UNDYING, 30);
    mc.level.playLocalSound(
        mc.player.getX(),
        mc.player.getY(),
        mc.player.getZ(),
        SoundEvents.TOTEM_USE,
        SoundSource.PLAYERS,
        1,
        1,
        false);
  }
}
