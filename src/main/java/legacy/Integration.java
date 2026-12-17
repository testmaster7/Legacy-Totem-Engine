package legacy;

import com.terraformersmc.modmenu.api.*;

public class Integration implements ModMenuApi {
  @Override
  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    return Menu::new;
  }
}
