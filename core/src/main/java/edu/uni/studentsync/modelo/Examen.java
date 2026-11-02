package edu.uni.studentsync.modelo;

import java.time.LocalDateTime;

/** Evaluación de un curso (parcial, final, práctica calificada). */
public class Examen extends Actividad {

    private final String curso;
    private Integer pesoPorcentaje;

    public Examen(int idUsuario, String titulo, String curso, LocalDateTime inicio, LocalDateTime fin) {
        super(idUsuario, titulo, inicio, fin);
        this.curso = curso;
    }

    @Override
    public String getTipo() { return "Examen"; }

    /** Indica si faltan menos de las horas dadas para el examen. */
    public boolean esProximo(LocalDateTime ahora, int horas) {
        return getInicio().isAfter(ahora) && getInicio().isBefore(ahora.plusHours(horas));
    }

    public String getCurso() { return curso; }
    public Integer getPesoPorcentaje() { return pesoPorcentaje; }
    public void setPesoPorcentaje(Integer pesoPorcentaje) { this.pesoPorcentaje = pesoPorcentaje; }
}
