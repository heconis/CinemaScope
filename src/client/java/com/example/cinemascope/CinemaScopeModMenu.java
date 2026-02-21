package com.example.cinemascope;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.example.cinemascope.screen.CinemaScopeConfigScreen;

public final class CinemaScopeModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return CinemaScopeConfigScreen::new;
    }
}
