package edu.uni.studentsync.desktop;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Window;

import java.util.List;
import java.util.prefs.Preferences;

/**
 * Tema claro u oscuro de la app. La preferencia se guarda en el equipo del usuario
 * (java.util.prefs del JDK, sin BD ni archivos extra) y se recuerda al volver a abrir la app.
 */
public final class Tema {

    private static final String CLAVE = "temaOscuro";
    private static final Preferences PREFERENCIAS = Preferences.userNodeForPackage(Tema.class);
    private static final String HOJA_OSCURA = MainApp.class.getResource(MainApp.RUTA_VISTAS + "oscuro.css").toExternalForm();

    private Tema() { }

    public static boolean esOscuro() { return PREFERENCIAS.getBoolean(CLAVE, false); }

    /** Guarda la preferencia y la aplica de inmediato a todas las ventanas abiertas. */
    public static void cambiar(boolean oscuro) {
        PREFERENCIAS.putBoolean(CLAVE, oscuro);
        for (Window ventana : Window.getWindows()) {
            if (ventana.getScene() != null) {
                aplicar(ventana.getScene());
            }
        }
    }

    /** Agrega o quita la hoja oscura (oscuro.css va encima de estilos.css y solo cambia colores). */
    static void aplicar(Scene escena) {
        aplicar(escena.getStylesheets());
    }

    /** Lo mismo para un nodo con hojas propias, como el panel de un diálogo. */
    static void aplicar(Parent raiz) {
        aplicar(raiz.getStylesheets());
    }

    private static void aplicar(List<String> hojas) {
        hojas.remove(HOJA_OSCURA);
        if (esOscuro()) {
            hojas.add(HOJA_OSCURA);
        }
    }
}
