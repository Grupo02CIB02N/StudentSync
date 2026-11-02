package edu.uni.studentsync.modelo;

import java.util.Arrays;
import java.util.regex.Pattern;

/** Cuenta del estudiante. No guarda la contraseña: solo los datos visibles. */
public class Usuario {

    /** Largo mínimo de la contraseña (pantalla de Registro). */
    public static final int MIN_CLAVE = 8;
    private static final Pattern USUARIO = Pattern.compile("[A-Za-z0-9._]{3,30}");
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    private final int idUsuario;
    private final String usuario;
    private final String nombres;
    private final String email;

    public Usuario(int idUsuario, String usuario, String nombres, String email) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.nombres = nombres;
        this.email = email;
    }

    public int getIdUsuario() { return idUsuario; }
    public String getUsuario() { return usuario; }
    public String getNombres() { return nombres; }
    public String getEmail() { return email; }

    /**
     * Valida los datos del formulario de Registro (mismos límites que la tabla Usuario).
     * Devuelve el mensaje para el usuario, o null si todo es correcto.
     */
    public static String validarRegistro(String usuario, String nombres, String email, char[] clave, char[] confirmacion) {
        if (vacio(usuario) || vacio(nombres) || vacio(email) || clave == null || clave.length == 0) {
            return "Complete todos los campos.";
        }
        if (!USUARIO.matcher(usuario).matches()) {
            return "El usuario debe tener de 3 a 30 caracteres: letras, números, punto o guion bajo.";
        }
        if (nombres.trim().length() > 80) {
            return "Los nombres no pueden pasar de 80 caracteres.";
        }
        if (email.length() > 100 || !EMAIL.matcher(email).matches()) {
            return "Ingrese un correo válido.";
        }
        if (clave.length < MIN_CLAVE) {
            return "La contraseña debe tener al menos " + MIN_CLAVE + " caracteres.";
        }
        if (!Arrays.equals(clave, confirmacion)) {
            return "Las contraseñas no coinciden.";
        }
        return null;
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
