package edu.uni.studentsync.modelo;

import java.time.LocalDateTime;

/** Pendiente con check y fecha límite opcional (tabla Tarea). */
public class Tarea {

    private int idTarea;
    private final int idUsuario;
    private final String titulo;
    private final LocalDateTime fechaLimite;
    private Integer idCategoria;
    private boolean completada;
    private Origen origen = Origen.Manual;

    public Tarea(int idUsuario, String titulo, LocalDateTime fechaLimite) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título es obligatorio.");
        }
        if (titulo.trim().length() > 150) {
            throw new IllegalArgumentException("El título no puede pasar de 150 caracteres.");
        }
        this.idUsuario = idUsuario;
        this.titulo = titulo.trim();
        this.fechaLimite = fechaLimite;
    }

    /** Pendiente cuya fecha límite ya pasó. */
    public boolean estaVencida(LocalDateTime ahora) {
        return !completada && fechaLimite != null && fechaLimite.isBefore(ahora);
    }

    public int getIdTarea() { return idTarea; }
    public void setIdTarea(int idTarea) { this.idTarea = idTarea; }
    public int getIdUsuario() { return idUsuario; }
    public String getTitulo() { return titulo; }
    public LocalDateTime getFechaLimite() { return fechaLimite; }
    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }
    public boolean isCompletada() { return completada; }
    public void setCompletada(boolean completada) { this.completada = completada; }
    public Origen getOrigen() { return origen; }
    public void setOrigen(Origen origen) { this.origen = origen; }
}
