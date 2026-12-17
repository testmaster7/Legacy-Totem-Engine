package legacy;

import static legacy.Config.*;
import static legacy.Option.*;

import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.*;

public class Menu extends Panel {
  static final String[] TABS = {"General", "Totem", "Pop", "Particles", "Highlight", "Profiles"};
  static final ItemStack SAMPLE = new ItemStack(Items.TOTEM_OF_UNDYING);
  int tab, scroll, count, rows, dest = 1;
  boolean advanced;
  String status = "";
  Runnable pending;

  record Row(String name, Option option, String action, Runnable run) {}

  final List<Row> lines = new ArrayList<>();

  public Menu(Screen parent) {
    super(parent, "Legacy Totem Engine");
  }

  @Override
  protected void init() {
    rows = Math.clamp((int) ((height - 84 * SCALE.f()) / (21 * SCALE.f())), 4, 10);
    center(348, 80 + rows * 21, SCALE.f());
    rebuild();
  }

  void add(Option... options) {
    for (Option o : options) lines.add(new Row(o.label, o, null, null));
  }

  void action(String label, String value, Runnable run) {
    lines.add(new Row(label, null, value, run));
  }

  void more() {
    action("Advanced settings", advanced ? "Hide −" : "Show +", () -> advanced = !advanced);
  }

  void confirm(Runnable r) {
    pending = r;
  }

  void rebuild() {
    hits.clear();
    lines.clear();
    if (pending != null) {
      button(
          48,
          h / 2 + 4,
          120,
          "Cancel",
          () -> {
            pending = null;
            rebuild();
          });
      button(
          180,
          h / 2 + 4,
          120,
          "Confirm",
          () -> {
            Runnable r = pending;
            pending = null;
            r.run();
            init();
          });
      return;
    }
    for (int i = 0; i < 6; i++) {
      int j = i;
      button(
          7 + i * 56,
          23,
          54,
          TABS[i],
          () -> {
            tab = j;
            scroll = 0;
            advanced = false;
            status = "";
            rebuild();
          });
    }
    switch (tab) {
      case 0 -> {
        add(MASTER, HAND, POP, FX, MARK);
        action("Restore vanilla settings", "Disable effects", () -> MASTER.set(0));
        action(
            "Reset all settings",
            "All 7 profiles",
            () ->
                confirm(
                    () -> {
                      data = new Config();
                      dirty();
                    }));
        more();
        if (advanced) add(TEXT, BG, BORDER, SCALE);
      }
      case 1 -> {
        add(HAND, SIZE, SYNC, MAIN);
        if (!SYNC.on()) add(OFF);
        add(EQUIP, MX, MY, MZ, OX, OY, OZ);
        more();
        if (advanced) add(RX, RY, RZ);
      }
      case 2 -> {
        add(POP, HIDE, PS, SPEED, LENGTH, ALPHA, PX, PY);
        action(
            "Displayed item",
            font.plainSubstrByWidth(current().item.split(":")[1], 135),
            () -> minecraft.gui.setScreen(new ItemsMenu(this)));
        add(SPIN, MOVE, LOCK);
        more();
        if (advanced) add(RATE);
        add(SOUND);
        if (SOUND.on()) add(MUTE, VOL, PITCH);
      }
      case 3 -> {
        add(FX, HIDEFX, OWN, OTHERS, FS, VELOCITY, GRAVITY, LIFE, FA, COUNT, MODE);
        if (MODE.get() == 7) add(PRESET);
        if (MODE.get() == 4) add(HUE, SAT, BRIGHT);
        if (Colors.slots() > 1) add(ORDER);
        if (MODE.get() == 5) add(BLEND);
        for (int i = 0; i < Colors.slots(); i++) add(COLORS[i]);
        more();
        if (advanced)
          add(VX, VY, OUT, JITTER, SX, SY, ROLL, TURN, RANDOMROLL, COLLIDE, IN, OUTFADE, RS, RL);
      }
      case 4 -> {
        add(MARK, MC, MA, MS, STYLE);
        if (STYLE.on()) add(LINE);
        add(INV, BAR, HUD, SHIELD, CHEST, ENDER, BOX, CREATIVE);
      }
      case 5 -> {
        action(
            "Active profile",
            "" + (data.active + 1) + " / 7",
            () -> {
              data.active = (data.active + 1) % 7;
              dest = (data.active + 1) % 7;
              dirty();
              init();
            });
        action(
            "Rename",
            font.plainSubstrByWidth(current().name, 136),
            () -> minecraft.gui.setScreen(new Rename(this)));
        action(
            "Copy to slot",
            "" + (dest + 1),
            () -> {
              do {
                dest = (dest + 1) % 7;
              } while (dest == data.active);
            });
        action(
            "Duplicate profile",
            "Copy",
            () -> confirm(() -> importJson(JSON.toJson(current()), dest)));
        action(
            "Export profile",
            "Copy JSON",
            () -> {
              minecraft.keyboardHandler.setClipboard(JSON.toJson(current()));
              status = "Copied";
            });
        action(
            "Import profile",
            "Paste JSON",
            () ->
                confirm(
                    () -> {
                      try {
                        importJson(minecraft.keyboardHandler.getClipboard(), data.active);
                        status = "Imported";
                      } catch (RuntimeException ex) {
                        status = "Invalid JSON";
                      }
                    }));
      }
    }
    count = lines.size();
    scroll = Math.clamp(scroll, 0, Math.max(0, count - rows));
    for (int i = scroll; i < Math.min(count, scroll + rows); i++) {
      Row r = lines.get(i);
      int y = 46 + 21 * (i - scroll);
      Option o = r.option;
      if (o == null) {
        button(
            187,
            y,
            148,
            r.action,
            () -> {
              r.run.run();
              rebuild();
            });
        continue;
      }
      boolean color = o.unit.equals("color");
      int x = 187;
      if (color && o.ordinal() >= C1.ordinal() && o.ordinal() <= C6.ordinal()) {
        Option enabled = ENABLE[o.ordinal() - C1.ordinal()];
        button(
            x,
            y,
            36,
            enabled.display(),
            () -> {
              enabled.set(1 - enabled.get());
              rebuild();
            });
        x += 38;
      }
      boolean slider = !color && o.choices == null && !o.unit.equals("bool");
      String tip =
          switch (o) {
            case SPEED, LENGTH -> "Pop time = 2 seconds × duration / speed";
            case LOCK -> "Keep the pop centered while it moves in depth";
            case GRAVITY -> "Negative rises, zero floats, positive falls";
            case OWN, OTHERS -> "Toggle visible totem bursts";
            case SCALE -> "Release to resize";
            default -> slider ? "Drag or scroll for precise steps" : o.label;
          };
      hits.add(
          new Hit(
              x,
              y,
              335 - x,
              18,
              o.display(),
              () -> {
                if (color) minecraft.gui.setScreen(new Picker(this, o));
                else if (o == PRESET) Colors.preset((o.get() + 1) % (o.max + 1));
                else {
                  o.set((o.get() + 1) % (o.max + 1));
                  if (o == MODE
                      && MODE.get() == 7
                      && PRESET.get() == 0
                      && !current().palettes.containsKey(0)) Colors.preset(1);
                }
                rebuild();
              },
              slider ? o : null,
              tip));
    }
    button(9, h - 26, 93, tab == 5 ? "Reset profile" : "Reset", () -> confirm(this::resetTab));
    if (tab == 2 && minecraft.player != null)
      button(
          126,
          h - 26,
          96,
          "Test Pop",
          () -> {
            minecraft.gui.setScreen(null);
            Legacy.test(minecraft);
          });
    button(w - 102, h - 26, 93, "Done", this::onClose);
  }

  void resetTab() {
    switch (tab) {
      case 0 -> reset(MASTER, SCALE);
      case 1 -> {
        reset(SIZE, RZ);
        HAND.set(1);
      }
      case 2 -> {
        reset(HIDE, PITCH);
        POP.set(1);
        current().item = "minecraft:totem_of_undying";
      }
      case 3 -> {
        reset(HIDEFX, RL);
        FX.set(1);
        current().palettes.clear();
      }
      case 4 -> {
        reset(MC, CREATIVE);
        MARK.set(0);
      }
      case 5 -> data.profiles[data.active] = new Profile(data.active);
    }
    dirty();
  }

  @Override
  public boolean mouseScrolled(double x, double y, double dx, double dy) {
    if (pending != null) return true;
    for (Hit hit : hits)
      if (hit.slider() != null && hit.inside(ux(x), uy(y))) {
        Option o = hit.slider();
        o.set(o.get() + (int) Math.signum(dy));
        if (o == SCALE) init();
        return true;
      }
    scroll -= (int) Math.signum(dy);
    rebuild();
    return true;
  }

  @Override
  void paint(GuiGraphicsExtractor g, int mx, int my) {
    if (pending != null) {
      g.centeredText(font, "Overwrite saved settings?", w / 2, h / 2 - 15, text());
      return;
    }
    g.fill(7 + 56 * tab, 40, 61 + 56 * tab, 42, text());
    for (int i = scroll; i < Math.min(count, scroll + rows); i++) {
      Row r = lines.get(i);
      int y = 46 + 21 * (i - scroll);
      g.text(font, r.name, 12, y + 5, text());
      if (r.option != null && r.option.unit.equals("color"))
        g.fill(165, y + 2, 179, y + 16, r.option.get());
    }
    if (count > rows) {
      int h1 = rows * 21;
      int a = 46 + h1 * scroll / count;
      g.fill(340, a, 342, a + h1 * rows / count, text());
    }
    if (tab == 4) {
      int y = h - 25;
      g.fill(165, y - 1, 183, y + 17, 0xff888888);
      if (MARK.on() && MASTER.on()) Marks.draw(g, 166, y);
      g.item(SAMPLE, 166, y);
    }
    if (tab == 5) g.centeredText(font, status, w / 2, h - 21, text());
  }

  @Override
  public void removed() {
    Config.save();
  }
}
