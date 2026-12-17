package legacy;

public enum Option {
  MASTER("Enable mod", true),
  HAND("Handheld", true),
  POP("Pop animation", true),
  FX("Particles", true),
  MARK("Highlight", false),
  TEXT("Text color", 0xffc4b5fd),
  BG("Background", 60, 5, 95, "%"),
  BORDER("Border opacity", 45, 0, 100, "%"),
  SCALE("GUI scale", 100, 70, 150, "%"),
  SIZE("Custom size", true),
  SYNC("Sync hands", true),
  MAIN("Main size", 100, 5, 200, "%"),
  OFF("Offhand size", 100, 5, 200, "%"),
  EQUIP("Skip equip", false),
  MX("Main X"),
  MY("Main Y"),
  MZ("Main depth"),
  OX("Offhand X"),
  OY("Offhand Y"),
  OZ("Offhand depth"),
  RX("Rotate X", 0, -180, 180, "°"),
  RY("Rotate Y", 0, -180, 180, "°"),
  RZ("Rotate Z", 0, -180, 180, "°"),
  HIDE("Hide pop", false),
  PS("Pop size", 100, 0, 200, "%"),
  SPEED("Pop speed", 100, 10, 500, "x"),
  LENGTH("Duration", 100, 10, 500, "x"),
  ALPHA("Opacity", 100, 0, 100, "%"),
  PX("Horizontal"),
  PY("Vertical"),
  SPIN("Rotation", true),
  MOVE("Translation", true),
  LOCK("Lock position", false),
  RATE("Rotation speed", 100, 0, 500, "x"),
  SOUND("Custom sound", false),
  MUTE("Mute activation", false),
  VOL("Volume", 100, 0, 100, "%"),
  PITCH("Pitch", 100, 50, 200, "x"),
  HIDEFX("Hide particles", false),
  OWN("Own particles", true),
  OTHERS("Other players", true),
  FS("Particle size", 100, 0, 300, "%"),
  VELOCITY("Speed", 100, 0, 500, "x"),
  GRAVITY("Gravity", 100, -300, 500, "x"),
  LIFE("Duration", 100, 10, 500, "x"),
  FA("Opacity", 100, 0, 100, "%"),
  COUNT("Amount", 100, 0, 200, "%"),
  MODE("Color mode", "Vanilla|Single|Dual|Multiple|Rainbow|Gradient|Random|Presets"),
  PRESET(
      "Preset",
      "Vanilla|Lavender|Purple|White|Black|Red|Blue|Cyan|Pink|Gold|Purple + White|Black +"
          + " Purple|Pastel|Pride|Trans|Bi|Pan|Ace|Nonbinary|Lesbian"),
  ORDER("Distribution", "Random|Sequential"),
  BLEND("Interpolate", true),
  HUE("Rainbow speed", 100, 0, 300, "x"),
  SAT("Saturation", 85, 0, 100, "%"),
  BRIGHT("Brightness", 100, 0, 100, "%"),
  C1("Color 1", 0xffc4b5fd),
  C2("Color 2", 0xffffffff),
  C3("Color 3", 0xff8b5cf6),
  C4("Color 4", 0xff7feaff),
  C5("Color 5", 0xffffaccd),
  C6("Color 6", 0xffffd850),
  E1("Slot 1", true),
  E2("Slot 2", true),
  E3("Slot 3", true),
  E4("Slot 4", true),
  E5("Slot 5", true),
  E6("Slot 6", true),
  VX("Horizontal speed", 100, 0, 500, "x"),
  VY("Vertical speed", 100, 0, 500, "x"),
  OUT("Outward velocity", 100, 0, 500, "x"),
  JITTER("Random velocity", 0, 0, 100, "%"),
  SX("Horizontal spread", 100, 0, 500, "x"),
  SY("Vertical spread", 100, 0, 500, "x"),
  ROLL("Particle rotation", false),
  TURN("Rotation speed", 100, -500, 500, "x"),
  RANDOMROLL("Random rotation", false),
  COLLIDE("Collision", true),
  IN("Fade in", false),
  OUTFADE("Fade out", true),
  RS("Random size", false),
  RL("Random lifetime", false),
  MC("Highlight color", 0xffc4b5fd),
  MA("Opacity", 35, 0, 100, "%"),
  MS("Size", 100, 10, 100, "%"),
  STYLE("Style", "Solid|Outline|Corners|Underline|Solid + outline"),
  LINE("Thickness", 1, 1, 5, " px"),
  INV("Player inventory", true),
  BAR("Inventory hotbar", true),
  HUD("In-game hotbar", true),
  SHIELD("Offhand", true),
  CHEST("Containers", true),
  ENDER("Ender chests", true),
  BOX("Shulker boxes", true),
  CREATIVE("Creative", true);
  final String label, unit;
  final int def, min, max;
  String[] choices;

  Option(String s, int d, int lo, int hi, String u) {
    label = s;
    def = d;
    min = lo;
    max = hi;
    unit = u;
  }

  Option(String s) {
    this(s, 0, -200, 200, "offset");
  }

  Option(String s, boolean b) {
    this(s, b ? 1 : 0, 0, 1, "bool");
  }

  Option(String s, int color) {
    this(s, color, Integer.MIN_VALUE, Integer.MAX_VALUE, "color");
  }

  Option(String s, String values) {
    this(s, 0, 0, values.split("[|]").length - 1, "choice");
    choices = values.split("[|]");
  }

  public int get() {
    Integer v = Config.current().values.get(this);
    return v == null ? def : v;
  }

  public boolean on() {
    return get() != 0;
  }

  public float f() {
    return get() / 100f;
  }

  public void set(int value) {
    Config.current().values.put(this, Math.clamp(value, min, max));
    Config.dirty();
  }

  private int cachedValue;
  private String cachedLabel;

  String display() {
    int v = get();
    if (cachedLabel != null && cachedValue == v) return cachedLabel;
    cachedValue = v;
    return cachedLabel =
        switch (unit) {
          case "bool" -> on() ? "ON" : "OFF";
          case "choice" -> choices[get()];
          case "x", "offset" ->
              String.format(java.util.Locale.ROOT, "%.2f", f()) + (unit.equals("x") ? "x" : "");
          case "color" -> Colors.hex(get());
          default -> get() + unit;
        };
  }

  public static final Option[] COLORS = {C1, C2, C3, C4, C5, C6}, ENABLE = {E1, E2, E3, E4, E5, E6};
}
