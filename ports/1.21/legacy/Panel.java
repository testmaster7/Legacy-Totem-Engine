package legacy;

import static legacy.Option.*;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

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

  void border(GuiGraphics g, int x, int y, int w, int h, int c) {
    g.fill(x, y, x + w, y + 1, c);
    g.fill(x, y + h - 1, x + w, y + h, c);
    g.fill(x, y + 1, x + 1, y + h - 1, c);
    g.fill(x + w - 1, y + 1, x + w, y + h - 1, c);
  }

  @Override
  public void renderBackground(GuiGraphics g, int mx, int my, float dt) {}

  @Override
  public boolean isPauseScreen() {
    return false;
  }

  @Override
  public void onClose() {
    Config.save();
    minecraft.setScreen(parent);
  }

  @Override
  public boolean keyPressed(int key,int scan,int mods) {
    if (key == 256) {
      onClose();
      return true;
    }
    if (!(getFocused() instanceof EditBox) && Legacy.key.matches(key,scan)) {
      onClose();
      return true;
    }
    return super.keyPressed(key,scan,mods);
  }

  double ux(double x) {
    return (x - left) / zoom;
  }

  double uy(double y) {
    return (y - top) / zoom;
  }

  @Override
  public boolean mouseClicked(double cx,double cy,int btn) {
    if (btn != 0) return true;
    for (int i = 0; i < hits.size(); i++) {
      Hit b = hits.get(i);
      if (!b.inside(ux(cx), uy(cy))) continue;
      if (b.slider != null) {
        drag = b;
        slide(ux(cx));
      } else b.action.run();
      return true;
    }
    return super.mouseClicked(cx,cy,btn);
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
  public boolean mouseDragged(double cx,double cy,int btn, double dx, double dy) {
    if (drag != null) {
      slide(ux(cx));
      return true;
    }
    return super.mouseDragged(cx,cy,btn,dx,dy);
  }

  @Override
  public boolean mouseReleased(double cx,double cy,int btn) {
    if (drag != null) {
      Option o = drag.slider;
      drag = null;
      if (o == SCALE) init();
      return true;
    }
    return super.mouseReleased(cx,cy,btn);
  }

  void paint(GuiGraphics g, int mx, int my) {}

  @Override
  public void render(GuiGraphics g, int mx, int my, float dt) {
    g.pose().pushPose();
    g.pose().translate(left,top,0);g.pose().scale(zoom,zoom,1);
    g.fill(0, 0, w, h, Math.round(BG.f() * 255) << 24);
    int edge = (text() & 0xffffff) | Math.round(BORDER.f() * 255) << 24;
    border(g, 0, 0, w, h, edge);
    g.drawCenteredString(font, title, w / 2, 8, text());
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
      g.drawCenteredString(
          font,
          b.slider == null ? b.label : b.slider.display(),
          x + b.w / 2,
          y + 5,
          hover ? -1 : text());
      if (hover) tip = b.tip;
    }
    g.pose().popPose();
    super.render(g, mx, my, dt);
    if (tip != null && drag == null) g.renderTooltip(font,Component.literal(tip), mx, my);
  }
}
