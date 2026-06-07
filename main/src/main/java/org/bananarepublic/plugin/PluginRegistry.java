package org.bananarepublic.plugin;

import java.io.File;

/**
 * PluginRegistry represents the Plugin registry class.
 */
public final class PluginRegistry {
    /**
     * Constructs a new PluginRegistry.
     */
    private PluginRegistry() {
    }

    /**
     * Resolve plugin jar.
     *
     * @param pluginName the plugin name
     * @return the resolve plugin jar value
     */
    public static File resolvePluginJar(String pluginName) {
        File jarFile = new File("plugins/" + pluginName.toLowerCase());
        if (!jarFile.exists()) {
            jarFile = new File("../plugins/" + pluginName.toLowerCase());
        }
        return jarFile;
    }
}
