package org.bananarepublic.plugin;

import java.util.ArrayList;
import java.util.List;

public final class PluginInstallService {
    public List<String> listInstalledPluginNames() {
        java.io.File pluginsDir = new java.io.File("plugins");
        if (!pluginsDir.exists() || !pluginsDir.isDirectory()) {
            return List.of();
        }
        List<String> names = new ArrayList<>();
        java.io.File[] files = pluginsDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".jar"));
        if (files != null) {
            for (java.io.File file : files) {
                names.add(file.getName());
            }
        }
        return names;
    }
}
