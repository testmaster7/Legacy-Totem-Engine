package legacy;

import static legacy.Option.*;

import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;

public class Colors {
  static final String[] THEMES = {
    "ffd536 54bd37",
    "c4b5fd",
    "923bea",
    "ffffff",
    "000000",
    "ff3636",
    "3485ff",
    "00ffff",
    "ff84c9",
    "ffd440",
    "973cff ffffff",
    "000000 973cff",
    "ffc5d9 ffe4a4 bdfddb a6ddff c4b5fd",
    "e40303 ff8c00 ffed00 008026 004dff 750787",
    "5bcefa f5a9b8 ffffff f5a9b8 5bcefa",
    "d60270 9b4f96 0038a8",
    "ff218c ffd800 21b1ff",
    "000000 a3a3a3 ffffff 800080",
    "fff430 ffffff 9c59d1 2d2d2d",
    "d52d00 ff9a56 ffffff d362a4 a30262"
  };

  static String hex(int c) {
    return String.format("#%06X", c & 0xffffff)
        + (c >>> 24 == 255 ? "" : String.format("%02X", c >>> 24));
  }

  static int parse(String s) {
    if (!s.matches("#?([a-fA-F0-9]{6}|[a-fA-F0-9]{8})")) throw new IllegalArgumentException();
    s = s.replace("#", "");
    int n = Integer.parseUnsignedInt(s, 16);
    return s.length() == 6 ? n | 0xff000000 : Integer.rotateRight(n, 8);
  }

  static void preset(int next) {
    int[] old = new int[12];
    for (int i = 0; i < 6; i++) {
      old[i] = COLORS[i].get();
      old[i + 6] = ENABLE[i].get();
    }
    if (PRESET.get() != 0 || Config.current().palettes.containsKey(0))
      Config.current().palettes.put(PRESET.get(), old);
    if (next == 0)
      Config.current()
          .palettes
          .putIfAbsent(0, new int[] {0xffffd536, 0xff54bd37, -1, -1, -1, -1, 1, 1, 0, 0, 0, 0});
    PRESET.set(next);
    int[] saved = Config.current().palettes.get(next);
    String[] t = THEMES[next].split(" ");
    for (int i = 0; i < 6; i++) {
      COLORS[i].set(saved != null ? saved[i] : i < t.length ? parse(t[i]) : COLORS[i].def);
      ENABLE[i].set(saved != null ? saved[i + 6] : i < t.length ? 1 : 0);
    }
  }

  static int slots() {
    return switch (MODE.get()) {
      case 1 -> 1;
      case 2 -> 2;
      case 3, 5, 7 -> 6;
      default -> 0;
    };
  }

  static int step;

  public static int sample() {
    var rng = ThreadLocalRandom.current();
    if (MODE.get() == 4)
      return Color.HSBtoRGB(
          (float) ((System.nanoTime() / 1e9 * HUE.f() % 6) / 6), SAT.f(), BRIGHT.f());
    if (MODE.get() == 6) return 0xff000000 | rng.nextInt(1 << 24);
    int count = 0;
    for (int i = 0; i < slots(); i++) if (ENABLE[i].on()) count++;
    if (count == 0) return -1;
    float value =
        ORDER.on()
            ? Math.floorMod(step++, MODE.get() == 5 ? 64 : count) / (MODE.get() == 5 ? 63f : count)
            : rng.nextFloat();
    boolean gradient = MODE.get() == 5 && BLEND.on();
    float pos = value * (gradient ? count - 1 : count);
    int a = Math.min(count - 1, (int) pos), b = Math.min(count - 1, a + 1);
    int ca = -1, cb = -1;
    for (int i = 0, j = 0; i < slots(); i++)
      if (ENABLE[i].on()) {
        if (j == a) ca = COLORS[i].get();
        if (j == b) cb = COLORS[i].get();
        j++;
      }
    if (!gradient) return ca;
    int c = 0;
    for (int k = 0; k < 32; k += 8) {
      int u = ca >>> k & 255, v = cb >>> k & 255;
      c |= Math.round(u + (v - u) * (pos - a)) << k;
    }
    return c;
  }
}
