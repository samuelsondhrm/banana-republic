package org.bananarepublic.plugin;

import java.io.File;

import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.plugin.loader.PluginLoader;
import org.bananarepublic.core.card.PluginDevelopmentCard;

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
        DevelopmentCard card = PluginLoader.loadPlugin(file, DevelopmentCard.class);
        return new PluginDevelopmentCard(file.getName(), card.getClass().getName(), card);
    }

    /**
     * Loads a card plugin by exact implementation class.
     *
     * @param file      plugin jar file
     * @param className fully qualified card class name
     * @return wrapped plugin card
     * @throws Exception if the jar or class cannot be loaded
     */
    public DevelopmentCard loadCard(File file, String className) throws Exception {
        DevelopmentCard card = PluginLoader.loadPluginExact(file, className, DevelopmentCard.class);
        return new PluginDevelopmentCard(file.getName(), className, card);
    }
}
