package org.bananarepublic.plugin;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bananarepublic.api.plugin.bot.PlayerStrategy;
import org.bananarepublic.api.plugin.loader.PluginLoader;
import org.bananarepublic.core.setup.DefaultGameSetup.PlayerConfig;

public final class BotPluginService {
    public Map<Integer, PlayerStrategy> loadStrategies(List<PlayerConfig> configs) {
        Map<Integer, PlayerStrategy> strategies = new HashMap<>();
        for (int i = 0; i < configs.size(); i++) {
            PlayerConfig config = configs.get(i);
            if (config.type() == null || config.type().equals("Human")) {
                continue;
            }
            try {
                strategies.put(i, loadStrategy(config.type()));
            } catch (Exception e) {
                System.err.println("Failed to load bot strategy for player " + config.name() + ": " + e.getMessage());
            }
        }
        return strategies;
    }

    private PlayerStrategy loadStrategy(String pluginName) throws Exception {
        File jarFile = PluginRegistry.resolvePluginJar(pluginName);
        String className = "org.bananarepublic.plugin.bot." + toBotClassName(pluginName);
        try {
            return PluginLoader.loadPlugin(jarFile, className, PlayerStrategy.class);
        } catch (Exception e) {
            return PluginLoader.loadPlugin(jarFile, PlayerStrategy.class);
        }
    }

    private String toBotClassName(String pluginName) {
        String botJarName = pluginName;
        if (botJarName.toLowerCase().endsWith(".jar")) {
            botJarName = botJarName.substring(0, botJarName.length() - 4);
        }
        if (botJarName.isEmpty()) {
            return "";
        }
        String className = botJarName.substring(0, 1).toUpperCase() + botJarName.substring(1).toLowerCase();
        if (className.endsWith("bot")) {
            className = className.substring(0, className.length() - 3) + "Bot";
        }
        return className;
    }
}
