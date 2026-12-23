package dev.justshu.seconduse;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Gives the mod a gear button in Mod Menu. Only loaded when Mod Menu is installed. */
public class SecondUseModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return SecondUseConfigScreen::new;
    }
}
