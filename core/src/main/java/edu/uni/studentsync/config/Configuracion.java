package edu.uni.studentsync.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Lee los valores de config.properties (contraseñas, tokens, API keys).
 * El archivo nunca se versiona: ver config.example.properties y .gitignore.
 * Se busca en el directorio actual y en sus padres, o en la ruta indicada
 * por la variable de entorno STUDENTSYNC_CONFIG.
 */
public final class Configuracion {

    private static final String NOMBRE_ARCHIVO = "config.properties";
    private static final int NIVELES_BUSQUEDA = 3;
    private static Properties propiedades;

    private Configuracion() { }

    /** Devuelve el valor de la clave o lanza una excepción si no existe. */
    public static String obtener(String clave) {
        String valor = cargar().getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta la clave '" + clave + "' en " + NOMBRE_ARCHIVO);
        }
        return valor.trim();
    }

    /** Devuelve el valor de la clave o el valor por defecto si no existe. */
    public static String obtener(String clave, String porDefecto) {
        String valor = cargar().getProperty(clave);
        return (valor == null || valor.isBlank()) ? porDefecto : valor.trim();
    }

    /** Devuelve el valor numérico de la clave o el valor por defecto. */
    public static int obtenerEntero(String clave, int porDefecto) {
        return Integer.parseInt(obtener(clave, String.valueOf(porDefecto)));
    }

    private static synchronized Properties cargar() {
        if (propiedades == null) {
            Path archivo = ubicarArchivo();
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(archivo)) {
                p.load(in);
            } catch (IOException ex) {
                throw new IllegalStateException("No se pudo leer " + archivo, ex);
            }
            propiedades = p;
        }
        return propiedades;
    }

    private static Path ubicarArchivo() {
        String rutaEnv = System.getenv("STUDENTSYNC_CONFIG");
        if (rutaEnv != null && !rutaEnv.isBlank()) {
            return Path.of(rutaEnv);
        }
        Path dir = Path.of("").toAbsolutePath();
        for (int i = 0; i <= NIVELES_BUSQUEDA && dir != null; i++) {
            Path candidato = dir.resolve(NOMBRE_ARCHIVO);
            if (Files.isRegularFile(candidato)) {
                return candidato;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("No se encontró " + NOMBRE_ARCHIVO
                + ". Copie config.example.properties como config.properties en la raíz del proyecto.");
    }
}
