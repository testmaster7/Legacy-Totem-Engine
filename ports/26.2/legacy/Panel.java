package legacy;

import static legacy.Option.*;

import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;

abstract class Panel extends Screen {
  final Screen parent;

  record Hit(int x, int y, int w, int h, String label, Runnable action, Option slider, String tip) {
    boolean inside(double mx, double my) {
      return mx >= x && mx < x + w && my >= y && my < y + h;
    }
  }

  final ArrayList<Hit> hits = new ArrayList<>();
  Hit drag;
  int left, top, w, h;
  float zoom = 1;

  Panel(Screen parent, String name) {
    super(Component.literal(name));
    this.parent = parent;
  }

  void center(int wide, int high, float scale) {
    zoom = Math.min(scale, Math.min((width - 4f) / wide, (height - 4f) / high));
    w = wide;
    h = high;
    left = Math.round((width - w * zoom) / 2);
    top = Math.round((height - h * zoom) / 2);
    hits.clear();
  }

  void button(int x, int y, int width, String text, Runnable act) {
    hits.add(new Hit(x, y, width, 18, text, act, null, null));
  }

  int text() {
    return (TEXT.get() >>> 24) < 40 ? 0xffc4b5fd : TEXT.get();
  }

  void border(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
    g.fill(x, y, x + w, y + 1, c);
    g.fill(x, y + h - 1, x + w, y + h, c);
    g.fill(x, y + 1, x + 1, y + h - 1, c);
    g.fill(x + w - 1, y + 1, x + w, y + h - 1, c);
  }

  @Override
  public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float dt) {}

  @Override
  public boolean isPauseScreen() {
    return false;
  }

  @Override
  public void onClose() {
    Config.save();
    minecraft.gui.setScreen(parent);
  }

  @Override
  public boolean keyPressed(KeyEvent e) {
    if (e.key() == 256) {
      onClose();
      return true;
    }
    if (!(getFocused() instanceof EditBox) && Legacy.key.matches(e)) {
      onClose();
      return true;
    }
    return super.keyPressed(e);
  }

  double ux(double x) {
    return (x - left) / zoom;
  }

  double uy(double y) {
    return (y - top) / zoom;
  }

  @Override
  public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
    if (e.button() != 0) return true;
    for (int i = 0; i < hits.size(); i++) {
      Hit b = hits.get(i);
      if (!b.inside(ux(e.x()), uy(e.y()))) continue;
      if (b.slider != null) {
        drag = b;
        slide(ux(e.x()));
      } else b.action.run();
      return true;
    }
    return super.mouseClicked(e, twice);
  }

  void slide(double x) {
    Option o = drag.slider;
    o.set(
        o.min
            + (int)
                Math.round(Math.clamp((x - drag.x - 3) / (drag.w - 6), 0, 1) * (o.max - o.min)));
    changed(o);
  }

  void changed(Option o) {}

  @Override
  public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
    if (drag != null) {
      slide(ux(e.x()));
      return true;
    }
    return super.mouseDragged(e, dx, dy);
  }

  @Override
  public boolean mouseReleased(MouseButtonEvent e) {
    if (drag != null) {
      Option o = drag.slider;
      drag = null;
      if (o == SCALE) init();
      return true;
    }
    return super.mouseReleased(e);
  }

  void paint(GuiGraphicsExtractor g, int mx, int my) {}

  @Override
  public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float dt) {
    g.pose().pushMatrix();
    g.pose().translate(left, top).scale(zoom);
    g.fill(0, 0, w, h, Math.round(BG.f() * 255) << 24);
    int edge = (text() & 0xffffff) | Math.round(BORDER.f() * 255) << 24;
    border(g, 0, 0, w, h, edge);
    g.centeredText(font, title, w / 2, 8, text());
    paint(g, (int) ux(mx), (int) uy(my));
    String tip = null;
    for (int i = 0; i < hits.size(); i++) {
      Hit b = hits.get(i);
      boolean hover = b.inside(ux(mx), uy(my));
      int x = b.x, y = b.y;
      g.fill(x, y, x + b.w, y + b.h, hover ? 0xdb464051 : 0xc3212026);
      border(g, x, y, b.w, b.h, hover ? 0xffffffff : edge);
      if (b.slider != null) {
        Option s = b.slider;
        int knob = x + 1 + Math.round((b.w - 6) * (s.get() - s.min) / (float) (s.max - s.min));
        g.fill(knob, y + 1, knob + 4, y + b.h - 1, 0xff9184ac);
      }
      g.centeredText(
          font,
          b.slider == null ? b.label : b.slider.display(),
          x + b.w / 2,
          y + 5,
          hover ? -1 : text());
      if (hover) tip = b.tip;
    }
    g.pose().popMatrix();
    super.extractRenderState(g, mx, my, dt);
    if (tip != null && drag == null) g.setTooltipForNextFrame(Component.literal(tip), mx, my);
  }
}
