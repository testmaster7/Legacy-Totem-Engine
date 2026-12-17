package legacy;
import net.minecraft.client.renderer.*;
import com.mojang.blaze3d.vertex.VertexConsumer;
public record Fade(VertexConsumer base) implements VertexConsumer {
 public static MultiBufferSource wrap(MultiBufferSource src){
  if(Option.ALPHA.get()==100)return src;
  return type->new Fade(src.getBuffer(type==Sheets.cutoutBlockSheet()?Sheets.translucentItemSheet():type));
 }
 public VertexConsumer addVertex(float x,float y,float z){base.addVertex(x,y,z);return this;}
 public VertexConsumer setColor(int r,int g,int b,int a){base.setColor(r,g,b,Math.round(a*Option.ALPHA.f()));return this;}
 public VertexConsumer setUv(float u,float v){base.setUv(u,v);return this;}
 public VertexConsumer setUv1(int u,int v){base.setUv1(u,v);return this;}
 public VertexConsumer setUv2(int u,int v){base.setUv2(u,v);return this;}
 public VertexConsumer setNormal(float x,float y,float z){base.setNormal(x,y,z);return this;}
}
