package edu.uni.studentsync.desktop;

import edu.uni.studentsync.modelo.Usuario;

/** Usuario que inició sesión en la aplicación de escritorio. */
public final class Sesion {

    private static Usuario usuarioActual;

    private Sesion() { }

    public static void iniciar(Usuario usuario) { usuarioActual = usuario; }

    public static void cerrar() { usuarioActual = null; }

    public static Usuario getUsuario() {
        if (usuarioActual == null) {
            throw new IllegalStateException("No hay una sesión iniciada.");
        }
        return usuarioActual;
    }
}
