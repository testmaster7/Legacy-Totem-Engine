package legacy;

import static legacy.Option.*;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;

public class Config {
  static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
  static Config data = new Config();
  static Path file;
  static long deadline;
  int version = 1, active;
  Profile[] profiles = new Profile[7];

  static class Profile {
    String name, item = "minecraft:totem_of_undying";
    EnumMap<Option, Integer> values = new EnumMap<>(Option.class);
    Map<Integer, int[]> palettes = new HashMap<>();

    Profile(int i) {
      name = "Profile " + (i + 1);
    }

    Profile validate() {
      if (name == null
          || name.isBlank()
          || name.length() > 32
          || item == null
          || !item.matches("[a-z0-9_.-]+:[a-z0-9/._-]{1,160}")
          || values == null) throw new IllegalArgumentException();
      values.remove(null);
      values.replaceAll((k, v) -> v == null ? k.def : Math.clamp(v, k.min, k.max));
      if (palettes == null) palettes = new HashMap<>();
      palettes
          .entrySet()
          .removeIf(
              e ->
                  e.getKey() == null
                      || e.getKey() < 0
                      || e.getKey() > PRESET.max
                      || e.getValue() == null
                      || e.getValue().length != 12);
      return this;
    }
  }

  Config() {
    for (int i = 0; i < 7; i++) profiles[i] = new Profile(i);
  }

  public static Profile current() {
    return data.profiles[data.active];
  }

  public static String item() {
    return current().item;
  }

  static void dirty() {
    deadline = System.nanoTime() + 350000000L;
  }

  static void load(Path path) {
    file = path;
    if (!Files.exists(file)) return;
    try {
      JsonObject j = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
      if (!j.has("version")) j.addProperty("version", 1);
      if (j.get("version").getAsInt() != 1) {
        file = null;
        System.err.println("Legacy Totem Engine: unsupported configuration, saving disabled");
        return;
      }
      Config c = JSON.fromJson(j, Config.class);
      if (c.profiles.length != 7) throw new IllegalArgumentException();
      c.active = Math.clamp(c.active, 0, 6);
      for (Profile p : c.profiles) p.validate();
      data = c;
    } catch (Exception e) {
      try {
        Files.copy(
            file,
            file.resolveSibling(file.getFileName() + ".broken-" + System.currentTimeMillis()));
      } catch (Exception ignored) {
        file = null;
      }
      data = new Config();
    }
  }

  static void save() {
    if (deadline == 0 || file == null) return;
    try {
      Files.createDirectories(file.getParent());
      Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
      Files.writeString(tmp, JSON.toJson(data));
      try {
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (AtomicMoveNotSupportedException e) {
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
      }
      deadline = 0;
    } catch (Exception e) {
      deadline = 0;
      System.err.println("Legacy Totem Engine save: " + e);
    }
  }

  static void importJson(String text, int index) {
    if (text.length() > 65536) throw new IllegalArgumentException();
    Profile p = JSON.fromJson(text, Profile.class).validate();
    data.profiles[index] = p;
    dirty();
  }

  static void reset(Option first, Option last) {
    for (Option o : EnumSet.range(first, last)) current().values.remove(o);
    dirty();
  }
}
