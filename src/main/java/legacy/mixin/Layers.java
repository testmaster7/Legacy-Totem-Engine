package legacy.mixin;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemStackRenderState.class)
public interface Layers {
  @Accessor("layers")
  ItemStackRenderState.LayerRenderState[] legacy$layers();

  @Accessor("activeLayerCount")
  int legacy$count();
}
