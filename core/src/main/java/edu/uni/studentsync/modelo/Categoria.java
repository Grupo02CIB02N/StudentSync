package edu.uni.studentsync.modelo;

/** Categoría de actividades o de finanzas definida por el usuario. */
public class Categoria {

    /** Ámbito en que se usa la categoría (CHECK en la tabla Categoria). */
    public enum Ambito { Actividad, Finanzas }

    private final int idCategoria;
    private final int idUsuario;
    private final String nombre;
    private final Ambito ambito;
    private final String color;

    public Categoria(int idCategoria, int idUsuario, String nombre, Ambito ambito, String color) {
        this.idCategoria = idCategoria;
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.ambito = ambito;
        this.color = color;
    }

    public int getIdCategoria() { return idCategoria; }
    public int getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }
    public Ambito getAmbito() { return ambito; }
    public String getColor() { return color; }

    @Override
    public String toString() { return nombre; }
}
