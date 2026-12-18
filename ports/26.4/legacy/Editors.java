package legacy;

import java.awt.Color;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import com.mojang.blaze3d.platform.NativeImage;import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;

abstract class Editor extends Panel {
  Editor(Screen p, String s) {
    super(p, s);
  }

  EditBox field(int x, int y, int size, String value, int len, String name) {
    EditBox e = new EditBox(font, left + x, top + y, size, 16, Component.literal(name));
    e.setMaxLength(len);
    e.setValue(value);
    return addRenderableWidget(e);
  }
}

class Rename extends Editor {
  Rename(Screen p) {
    super(p, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.97b20ae7", "Rename profile"));
  }

  @Override
  protected void init() {
    center(224, 84, 1);
    var e = field(12, 27, 200, Config.current().name, 32, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.24eeab", "Name"));
    setInitialFocus(e);
    button(12, 54, 95, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.77df1a9a", "Cancel"), this::onClose);
    button(
        116,
        54,
        96,
        net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.27359d", "Save"),
        () -> {
          if (!e.getValue().isBlank()) {
            Config.current().name = e.getValue().strip();
            Config.dirty();
            onClose();
          }
        });
  }
}

class ItemsMenu extends Editor {
  final List<ItemStack> all = new ArrayList<>(), found = new ArrayList<>();
  String query = "";
  int offset, rows;

  ItemsMenu(Screen p) {
    super(p, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.4d491f12", "Displayed item"));
    for (Item it : BuiltInRegistries.ITEM) if (it != Items.AIR) all.add(it.getDefaultInstance());
  }

  @Override
  protected void init() {
    rows = Math.clamp((height - 86) / 20, 3, 9);
    center(270, 80 + rows * 20, 1);
    var e = field(12, 24, 246, query, 80, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.b955d768", "Search items"));
    e.setHint(Component.literal(net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.716535be", "Search items…")));
    e.setResponder(this::filter);
    setInitialFocus(e);
    filter(query);
    button(84, h - 25, 102, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.77df1a9a", "Cancel"), this::onClose);
  }

  void filter(String str) {
    query = str;
    offset = 0;
    found.clear();
    String lower = str.toLowerCase(Locale.ROOT);
    for (var s : all)
      if (s.getHoverName().getString().toLowerCase(Locale.ROOT).contains(lower)
          || BuiltInRegistries.ITEM.getKey(s.getItem()).toString().contains(lower)) found.add(s);
  }

  int index(int x, int y) {
    return x < 15 || x >= 255 || y < 46 || y >= 46 + 20 * rows
        ? -1
        : offset * 12 + (y - 46) / 20 * 12 + (x - 15) / 20;
  }

  @Override
  public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
    int i = index((int) ux(e.x()), (int) uy(e.y()));
    if (i >= 0 && i < found.size()) {
      Config.current().item = BuiltInRegistries.ITEM.getKey(found.get(i).getItem()).toString();
      Config.dirty();
      onClose();
      return true;
    }
    return super.mouseClicked(e, twice);
  }

  @Override
  public boolean mouseScrolled(double x, double y, double dx, double dy) {
    offset =
        Math.clamp(offset - (int) Math.signum(dy), 0, Math.max(0, (found.size() + 11) / 12 - rows));
    return true;
  }

  @Override
  void paint(GuiGraphicsExtractor g, int mx, int my) {
    int hover = index(mx, my);
    for (int i = 0; i < rows * 12 && offset * 12 + i < found.size(); i++) {
      int x = 15 + i % 12 * 20, y = 46 + i / 12 * 20;
      var s = found.get(offset * 12 + i);
      boolean over = hover == offset * 12 + i;
      g.fill(x, y, x + 19, y + 19, over ? 0x99909090 : 0x55101010);
      g.item(s, x + 2, y + 2);
      if (over) g.setTooltipForNextFrame(font, s, mx + left, my + top);
    }
    if (found.isEmpty()) g.centeredText(font, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.d30858c1", "No items"), w / 2, 60, text());
  }
}

class Picker extends Editor {
  static final Identifier ID = Identifier.fromNamespaceAndPath("legacy_totem_engine", "picker");
  final Option option;
  final EditBox[] boxes = new EditBox[4];
  final float[] hsv = new float[3];
  NativeImage texture;TextureResources gpu;
  boolean syncing;
  int moving, color;
  float cached = -1;

  Picker(Screen p, Option o) {
    super(p, Lang.tr(o.label));
    option = o;
  }

  @Override
  protected void init() {
    center(302, 180, 1);
    if (texture == null) {
      texture = new NativeImage(180,88,true);
      
      for (int x = 0; x < 88; x++)
        for (int y = 0; y < 88; y++) {
          double a = x - 44, b = y - 44, r = Math.hypot(a, b);
          texture
              
              .setPixel(x, y, r > 43 ? 0 : Color.HSBtoRGB(hue(a, b), (float) (r / 43), 1));
        }
    }
    for (int i = 0; i < 4; i++) {
      int n = i;
      boxes[i] =
          field(
              i == 0 ? 197 : 220,
              23 + 20 * i,
              i == 0 ? 96 : 73,
              "",
              i == 0 ? 9 : 3,
              i == 0 ? "HEX" : "RGB".substring(i - 1, i));
      boxes[i].setResponder(str -> input(n, str));
    }
    update(option.get(), -1, true);
    button(9, 151, 65, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.202395", "Copy"), () -> minecraft.keyboardHandler.setClipboard(Colors.hex(color)));
    button(80, 151, 65, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.4952e73", "Paste"), () -> input(-1, minecraft.keyboardHandler.getClipboard().strip()));
    button(151, 151, 65, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.4b32d2f", "Reset"), () -> update(option.def, -1, true));
    button(222, 151, 71, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.2097a2", "Done"), this::onClose);
  }

  static float hue(double x, double y) {
    return (float) ((Math.atan2(y, x) / (2 * Math.PI) + 1) % 1);
  }

  void input(int i, String str) {
    if (syncing) return;
    try {
      if (i <= 0) update(Colors.parse(str), i, true);
      else if (str.matches("[0-9]{1,3}")) {
        int v = Integer.parseInt(str), shift = (3 - i) * 8;
        if (v <= 255) update((color & ~(255 << shift)) | (v << shift), i, true);
      }
    } catch (IllegalArgumentException ignored) {
    }
  }

  void update(int c, int skip, boolean fromRGB) {
    color = c;
    if (c != option.get()) option.set(c);
    if (fromRGB) Color.RGBtoHSB(c >> 16 & 255, c >> 8 & 255, c & 255, hsv);
    syncing = true;
    for (int i = 0; i < 4; i++)
      if (i != skip)
        boxes[i].setValue(i == 0 ? Colors.hex(c) : Integer.toString(c >> ((3 - i) * 8) & 255));
    syncing = false;
    if (cached != hsv[0]) {
      cached = hsv[0];
      for (int x = 0; x < 88; x++)
        for (int y = 0; y < 88; y++)
          texture.setPixel(92 + x, y, Color.HSBtoRGB(cached, x / 87f, 1 - y / 87f));
      if(gpu==null)gpu=TextureResources.from2dImage(()->net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.60768ec2", "Legacy color picker"),texture);else texture.writeToGpuTexture(com.mojang.blaze3d.systems.RenderSystem.getDevice().createCommandEncoder(),gpu.texture());
    }
  }

  void move(double x, double y) {
    if (moving == 3) {
      update(
          (color & 0xffffff) | (int) Math.round(Math.clamp((x - 10) / 282, 0f, 1f) * 255) << 24,
          -1,
          false);
      return;
    }
    if (moving == 1) {
      hsv[0] = hue(x - 53, y - 67);
      hsv[1] = (float) Math.min(1, Math.hypot(x - 53, y - 67) / 43);
    } else {
      hsv[1] = (float) Math.clamp((x - 101) / 87, 0, 1);
      hsv[2] = (float) Math.clamp(1 - (y - 23) / 87, 0, 1);
    }
    update(color & 0xff000000 | Color.HSBtoRGB(hsv[0], hsv[1], hsv[2]) & 0xffffff, -1, false);
  }

  @Override
  public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
    double x = ux(e.x()), y = uy(e.y());
    moving =
        Math.hypot(x - 53, y - 67) <= 44
            ? 1
            : x >= 101 && x <= 189 && y >= 23 && y <= 111
                ? 2
                : y >= 125 && y <= 147 && x >= 9 && x <= 293 ? 3 : 0;
    if (moving != 0) {
      setFocused(null);
      move(x, y);
      return true;
    }
    return super.mouseClicked(e, twice);
  }

  @Override
  public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
    if (moving != 0) {
      move(ux(e.x()), uy(e.y()));
      return true;
    }
    return super.mouseDragged(e, dx, dy);
  }

  @Override
  public boolean mouseReleased(MouseButtonEvent e) {
    moving = 0;
    return super.mouseReleased(e);
  }

  @Override
  void paint(GuiGraphicsExtractor g, int mx, int my) {
    g.blit(gpu.textureView(),gpu.sampler(),9,23,180,88,0f,1f,0f,1f);
    double a = hsv[0] * Math.PI * 2;
    border(
        g,
        51 + (int) (43 * hsv[1] * Math.cos(a)),
        65 + (int) (43 * hsv[1] * Math.sin(a)),
        5,
        5,
        -1);
    border(
        g,
        99 + Math.round(hsv[1] * 87),
        21 + Math.round((1 - hsv[2]) * 87),
        5,
        5,
        hsv[2] > .6 ? -16777216 : -1);
    for (int i = 0; i < 3; i++)
      g.text(font, "RGB".substring(i, i + 1), 201, 47 + i * 20, text());
    g.fill(197, 103, 293, 118, color);
    g.text(font, net.minecraft.locale.Language.getInstance().getOrDefault("legacy_totem_engine.ui.17b08feb", "Opacity") + "  " + Math.round((color >>> 24) / 2.55) + "%", 10, 115, text());
    int pos = 10 + Math.round((color >>> 24) * 282 / 255f);
    g.fill(10, 132, 292, 139, 0xff37373d);
    g.fill(10, 132, pos, 139, 0xff000000 | color);
    g.fill(pos - 2, 129, pos + 2, 142, -1);
  }

  @Override
  public void removed() {
    if(gpu!=null)gpu.close();gpu=null;if(texture!=null)texture.close();
    texture = null;
    cached = -1;
  }
}
