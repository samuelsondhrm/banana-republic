package org.bananarepublic.api.plugin.loader;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * PluginLoader represents the Plugin loader class.
 */
public final class PluginLoader {

    /**
     * Constructs a new PluginLoader.
     */
    private PluginLoader() {
    }

    /**
     * Load plugin secara dinamis dari file JAR menggunakan URLClassLoader dan Java
     * Reflection.
     * Caller bertanggung jawab ke ref dari instance yang di-return (plis)
     * URLClassLoader tetap terbuka untuk menjaga lifetime plugin.
     *
     * @param <T>             the expected plugin type
     * @param jarFile         nama file .jar yang berisi plugin
     * @param className       fully-qualified class name dari implementasi plugin
     * @param pluginInterface interface plugin yang diharapkan (misal
     *                        {@code GreedyBot.class})
     * @return loaded plugin instance
     * @throws Exception          if loading or constructing the plugin fails
     * @throws ClassCastException jika kelas yang dimuat tidak mengimplementasikan
     *                            {@code pluginInterface}
     */
    public static <T> T loadPlugin(File jarFile, String className, Class<T> pluginInterface)
            throws Exception {
        URL[] urls = { jarFile.toURI().toURL() };
        URLClassLoader classLoader = new URLClassLoader(urls, PluginLoader.class.getClassLoader());
        try {
            Class<?> clazz = Class.forName(className, true, classLoader);
            if (!pluginInterface.isAssignableFrom(clazz)) {
                throw new ClassCastException(
                        "Plugin class '" + className + "' does not implement " + pluginInterface.getName());
            }
            return pluginInterface.cast(clazz.getDeclaredConstructor().newInstance());
        } catch (ClassNotFoundException cnfe) {
            try (java.util.jar.JarFile jar = new java.util.jar.JarFile(jarFile)) {
                java.util.Enumeration<java.util.jar.JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    java.util.jar.JarEntry entry = entries.nextElement();
                    if (entry.isDirectory() || !entry.getName().endsWith(".class")) {
                        continue;
                    }
                    String name = entry.getName().substring(0, entry.getName().length() - 6).replace('/', '.');
                    try {
                        Class<?> clazz = Class.forName(name, true, classLoader);
                        if (pluginInterface.isAssignableFrom(clazz) && !clazz.isInterface()
                                && !java.lang.reflect.Modifier.isAbstract(clazz.getModifiers())) {
                            return pluginInterface.cast(clazz.getDeclaredConstructor().newInstance());
                        }
                    } catch (Throwable t) {
                    }
                }
            }
            classLoader.close();
            throw cnfe;
        } catch (Exception e) {
            classLoader.close();
            throw e;
        }
    }

    /**
     * Loads a plugin class by exact fully qualified class name.
     *
     * @param <T>             the expected plugin type
     * @param jarFile         plugin jar file
     * @param className       fully qualified class name to load
     * @param pluginInterface expected plugin interface
     * @return loaded plugin instance
     * @throws Exception if loading or constructing the plugin fails
     */
    public static <T> T loadPluginExact(File jarFile, String className, Class<T> pluginInterface)
            throws Exception {
        URL[] urls = { jarFile.toURI().toURL() };
        URLClassLoader classLoader = new URLClassLoader(urls, PluginLoader.class.getClassLoader());
        try {
            Class<?> clazz = Class.forName(className, true, classLoader);
            if (!pluginInterface.isAssignableFrom(clazz)) {
                throw new ClassCastException(
                        "Plugin class '" + className + "' does not implement " + pluginInterface.getName());
            }
            return pluginInterface.cast(clazz.getDeclaredConstructor().newInstance());
        } catch (Exception e) {
            classLoader.close();
            throw e;
        }
    }

    /**
     * Load plugin.
     *
     * @param <T>             the expected plugin type
     * @param jarFile         the jar file
     * @param pluginInterface the plugin interface
     * @return the load plugin value
     * @throws Exception if an error occurs
     */
    public static <T> T loadPlugin(File jarFile, Class<T> pluginInterface) throws Exception {
        URL[] urls = { jarFile.toURI().toURL() };
        URLClassLoader classLoader = new URLClassLoader(urls, PluginLoader.class.getClassLoader());
        try (java.util.jar.JarFile jar = new java.util.jar.JarFile(jarFile)) {
            java.util.Enumeration<java.util.jar.JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                java.util.jar.JarEntry entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().endsWith(".class")) {
                    continue;
                }
                String className = entry.getName().substring(0, entry.getName().length() - 6).replace('/', '.');
                try {
                    Class<?> clazz = Class.forName(className, true, classLoader);
                    if (pluginInterface.isAssignableFrom(clazz) && !clazz.isInterface()
                            && !java.lang.reflect.Modifier.isAbstract(clazz.getModifiers())) {
                        return pluginInterface.cast(clazz.getDeclaredConstructor().newInstance());
                    }
                } catch (Throwable t) {
                    // Ignore
                }
            }
        }
        classLoader.close();
        throw new ClassNotFoundException(
                "No class implementing " + pluginInterface.getName() + " found in " + jarFile.getName());
    }
}
