package org.bananarepublic.plugin;

import java.io.File;

import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.plugin.loader.PluginLoader;

/**
 * CardPluginService represents the Card plugin service class.
 */
public final class CardPluginService {
    /**
     * Constructs a new CardPluginService.
     */
    public CardPluginService() {
    }

    /**
     * Load card.
     *
     * @param file the file
     * @return the load card value
     * @throws Exception if an error occurs
     */
    public DevelopmentCard loadCard(File file) throws Exception {
        return PluginLoader.loadPlugin(file, DevelopmentCard.class);
    }
}
