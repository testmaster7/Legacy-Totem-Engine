package legacy;

import static legacy.Option.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class Marks {
  public static void draw(GuiGraphicsExtractor g, int x, int y) {
    int n = 2 * Math.clamp(Math.round(8 * MS.f()), 1, 8), d = (16 - n) / 2;
    x += d;
    y += d;
    int style = STYLE.get(),
        t = Math.min(n / 2, LINE.get()),
        c = MC.get(),
        a = Math.round((c >>> 24) * MA.f());
    c = c & 0xffffff | a << 24;
    if (style == 0 || style == 4) g.fill(x, y, x + n, y + n, c);
    if (style == 0) return;
    if (style == 3) {
      g.fill(x, y + n - t, x + n, y + n, c);
      return;
    }
    int w = style == 2 ? Math.max(t, n / 3) : n / 2;
    for (int i = 0; i < 2; i++)
      for (int j = 0; j < 2; j++) {
        int xx = x + i * (n - w), yy = y + j * (n - w);
        g.fill(xx, y + j * (n - t), xx + w, y + j * (n - t) + t, c);
        if (w > t)
          g.fill(x + i * (n - t), yy + (1 - j) * t, x + i * (n - t) + t, yy + w - j * t, c);
      }
  }
}
