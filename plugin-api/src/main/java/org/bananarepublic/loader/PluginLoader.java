package org.bananarepublic.loader;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;

public final class PluginLoader {

    private PluginLoader() {
    }

    /**
     * Load plugin secara dinamis dari file JAR menggunakan URLClassLoader dan Java
     * Reflection.
     * Caller bertanggung jawab ke ref dari instance yang di-return (plis)
     * URLClassLoader tetap terbuka untuk menjaga lifetime plugin.
     *
     * @param jarFile         nama file .jar yang berisi plugin
     * @param className       fully-qualified class name dari implementasi plugin
     * @param pluginInterface interface plugin yang diharapkan (misal
     *                        {@code GreedyBot.class})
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
        } catch (Exception e) {
            classLoader.close();
            throw e;
        }
    }
}
