package edu.uni.studentsync.modelo;

/** Cuenta del estudiante. No guarda la contraseña: solo los datos visibles. */
public class Usuario {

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
}
