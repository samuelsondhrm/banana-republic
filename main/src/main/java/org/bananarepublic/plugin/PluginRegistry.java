package org.bananarepublic.plugin;

import java.io.File;

public final class PluginRegistry {
    private PluginRegistry() {
    }

    public static File resolvePluginJar(String pluginName) {
        File jarFile = new File("plugins/" + pluginName.toLowerCase());
        if (!jarFile.exists()) {
            jarFile = new File("../plugins/" + pluginName.toLowerCase());
        }
        return jarFile;
    }
}
