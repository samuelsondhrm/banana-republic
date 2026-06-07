package org.bananarepublic.core.card;

import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.plugin.card.CardEffectScope;

/**
 * Development card loaded from an external plugin jar with metadata needed for
 * save/load.
 */
public final class PluginDevelopmentCard implements DevelopmentCard {
    /**
     * Prefix for plugin card ids in save files.
     */
    public static final String SAVE_PREFIX = "plugin:";

    /**
     * Plugin jar file name.
     */
    private final String jarFileName;
    /**
     * Fully qualified plugin card class name.
     */
    private final String className;
    /**
     * Loaded card implementation.
     */
    private final DevelopmentCard delegate;

    /**
     * Constructs a new PluginDevelopmentCard.
     *
     * @param jarFileName plugin jar file name
     * @param className   fully qualified class name
     * @param delegate    loaded card implementation
     */
    public PluginDevelopmentCard(String jarFileName, String className, DevelopmentCard delegate) {
        this.jarFileName = jarFileName;
        this.className = className;
        this.delegate = delegate;
    }

    /**
     * Gets the plugin jar file name.
     *
     * @return plugin jar file name
     */
    public String getJarFileName() {
        return jarFileName;
    }

    /**
     * Gets the plugin card class name.
     *
     * @return fully qualified class name
     */
    public String getClassName() {
        return className;
    }

    /**
     * Returns the wrapped card implementation.
     *
     * @return delegate card
     */
    public DevelopmentCard getDelegate() {
        return delegate;
    }

    /**
     * Builds the stable save id for this plugin card.
     *
     * @return plugin save id
     */
    public String toSaveId() {
        return SAVE_PREFIX + jarFileName + ":" + className;
    }

    /**
     * Gets the card name from the wrapped plugin.
     *
     * @return plugin card name
     */
    @Override
    public String getCardName() {
        return delegate.getCardName();
    }

    /**
     * Gets the card description from the wrapped plugin.
     *
     * @return plugin card description
     */
    @Override
    public String getDescription() {
        return delegate.getDescription();
    }

    /**
     * Applies the wrapped plugin card effect.
     *
     * @param scope  card effect scope
     * @param target player using the card
     */
    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        delegate.applyEffect(scope, target);
    }
}
