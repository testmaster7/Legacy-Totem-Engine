package legacy.mixin;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemStackRenderState.LayerRenderState.class)
public interface Tints {
  @Accessor("quads")
  net.minecraft.client.resources.model.geometry.ItemQuads legacy$quads();
}
