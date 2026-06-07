package org.bananarepublic.plugin;

import java.io.File;

/**
 * PluginRegistry represents the Plugin registry class.
 */
public final class PluginRegistry {
    /**
     * System property used by tests or launchers to point at a plugin directory.
     */
    public static final String PLUGIN_DIR_PROPERTY = "bananarepublic.plugins.dir";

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
        String lowerName = pluginName.toLowerCase();
        String configuredDir = System.getProperty(PLUGIN_DIR_PROPERTY);
        String[] dirs = configuredDir == null || configuredDir.isBlank()
                ? new String[] { "plugins", "main/plugins", "../plugins" }
                : new String[] { configuredDir, "plugins", "main/plugins", "../plugins" };
        for (String dir : dirs) {
            File jarFile = new File(dir, pluginName);
            if (jarFile.exists()) {
                return jarFile;
            }
            jarFile = new File(dir, lowerName);
            if (jarFile.exists()) {
                return jarFile;
            }
        }
        return new File("plugins", pluginName);
    }
}
