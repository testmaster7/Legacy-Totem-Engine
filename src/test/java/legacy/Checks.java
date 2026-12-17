package legacy;

import static legacy.Config.*;
import static legacy.Option.*;

import java.nio.file.*;

public class Checks {
  public static void main(String[] args) throws Exception {
    Path p = Files.createTempDirectory("legacy-test").resolve("config.json");
    load(p);
    for (Option o : Option.values()) {
      o.set(Integer.MAX_VALUE);
      assert o.get() == o.max;
      o.set(Integer.MIN_VALUE);
      assert o.get() == o.min;
      o.set(o.def);
      assert o.get() == o.def;
    }
    for (int i = 0; i < 7; i++) {
      data.active = i;
      MAIN.set(20 + i);
      current().name = "Slot " + i;
    }
    save();
    data = new Config();
    load(p);
    assert data.active == 6;
    for (int i = 0; i < 7; i++) {
      data.active = i;
      assert MAIN.get() == 20 + i;
      assert current().name.equals("Slot " + i);
    }
    importJson(JSON.toJson(current()), 1);
    MAIN.set(80);
    data.active = 1;
    assert MAIN.get() == 26;
    for (int i = 0; i < 10000; i++) {
      int a = i * 712871;
      assert Colors.parse(Colors.hex(a)) == a;
    }
    for (String value : new String[] {"", "##ffff00", "#fffff", "AAZZAA", "1234567"}) {
      try {
        Colors.parse(value);
        throw new AssertionError();
      } catch (IllegalArgumentException ok) {
      }
    }
    MODE.set(3);
    ORDER.set(1);
    for (Option o : COLORS) assert Colors.sample() == o.get();
    assert Colors.THEMES.length == PRESET.choices.length;
    for (int i = 0; i < Colors.THEMES.length; i++) Colors.preset(i);
    C1.set(0xff445566);
    Colors.preset(2);
    Colors.preset(PRESET.max);
    assert C1.get() == 0xff445566;
    MODE.set(7);
    Colors.preset(3);
    assert Colors.sample() == 0xffffffff;
    C1.set(Colors.parse("#FFFFFF80"));
    assert Colors.sample() == 0x80ffffff;
    Colors.preset(10);
    assert Colors.sample() != Colors.sample();
    Files.writeString(p, "{broken");
    load(p);
    assert MAIN.get() == 100;
    for (int t = 0; t < 10000; t++) {
      int total = 0;
      for (int i = 0; i < 100; i++) total += BurstBudget.take(t, 32);
      assert total == 96;
    }
    System.out.println(
        "Passed: "
            + Option.values().length
            + " ranges, profiles, JSON, backup, palettes, 10000 color round trips");
  }
}
