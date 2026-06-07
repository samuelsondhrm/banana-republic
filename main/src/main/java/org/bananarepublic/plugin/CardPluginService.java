package org.bananarepublic.plugin;

import java.io.File;

import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.plugin.loader.PluginLoader;

public final class CardPluginService {
    public DevelopmentCard loadCard(File file) throws Exception {
        return PluginLoader.loadPlugin(file, DevelopmentCard.class);
    }
}
