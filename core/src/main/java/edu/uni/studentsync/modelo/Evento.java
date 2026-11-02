package edu.uni.studentsync.modelo;

import java.time.LocalDateTime;

/** Cualquier otra actividad con hora: reunión, cita, trabajo, etc. */
public class Evento extends Actividad {

    private final String lugar;

    public Evento(int idUsuario, String titulo, LocalDateTime inicio, LocalDateTime fin, String lugar) {
        super(idUsuario, titulo, inicio, fin);
        this.lugar = lugar;
    }

    @Override
    public String getTipo() { return "Evento"; }

    public String getLugar() { return lugar; }
}
