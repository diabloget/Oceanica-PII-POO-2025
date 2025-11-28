package diblo.oceanica.ui;

import javafx.scene.image.Image;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ImageLoader {
    private static Map<String, Image> cache = new HashMap<>();

    public static Image getImage(String name) {
        if (name == null || name.isEmpty()) return null;
        if (cache.containsKey(name)) return cache.get(name);

        Image img = null;

        // 1. ¿Es una ruta de archivo local cargada por el usuario? (ej: file:/C:/...)
        // Si tiene ":" o "/", asumimos que es una ruta completa o URL.
        if (name.contains(":") || name.startsWith("/")) {
            try {
                img = new Image(name);
                if (!img.isError()) {
                    cache.put(name, img);
                    return img;
                }
            } catch (Exception e) { /* Ignorar y probar classpath */ }
        }

        // 2. Si no es ruta local, asumimos recurso del proyecto (images/...)
        // Normalizamos nombre añadiendo .png solo si falta
        String resourceName = name;
        if (!name.toLowerCase().endsWith(".png") && !name.toLowerCase().endsWith(".jpg")) {
            resourceName = name + ".png";
        }

        try {
            // Intentos de carga desde resources
            InputStream is = ImageLoader.class.getResourceAsStream("/images/" + resourceName);
            if (is == null) is = ImageLoader.class.getResourceAsStream("images/" + resourceName);
            if (is == null) is = ImageLoader.class.getResourceAsStream("/" + resourceName);

            if (is != null) {
                img = new Image(is);
                cache.put(name, img);
                return img;
            }
        } catch (Exception e) {
            System.out.println("Error cargando recurso: " + resourceName);
        }

        // Fallback visual si todo falla (para depuración)
        return null;
    }
}