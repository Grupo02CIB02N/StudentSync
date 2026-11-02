package edu.uni.studentsync.modelo;

import java.time.LocalDateTime;

/** Evaluación de un curso (parcial, final, práctica calificada). */
public class Examen extends Actividad {

    private final String curso;
    private Integer pesoPorcentaje;
    private String lugar;

    public Examen(int idUsuario, String titulo, String curso, LocalDateTime inicio, LocalDateTime fin) {
        super(idUsuario, titulo, inicio, fin);
        this.curso = curso;
    }

    @Override
    public String getTipo() { return "Examen"; }

    @Override
    protected Actividad copiar(LocalDateTime inicio, LocalDateTime fin) {
        Examen copia = new Examen(getIdUsuario(), getTitulo(), curso, inicio, fin);
        copia.pesoPorcentaje = pesoPorcentaje;
        copia.lugar = lugar;
        return copia;
    }

    /** Indica si faltan menos de las horas dadas para el examen. */
    public boolean esProximo(LocalDateTime ahora, int horas) {
        return getInicio().isAfter(ahora) && getInicio().isBefore(ahora.plusHours(horas));
    }

    public String getCurso() { return curso; }
    public Integer getPesoPorcentaje() { return pesoPorcentaje; }
    public void setPesoPorcentaje(Integer pesoPorcentaje) { this.pesoPorcentaje = pesoPorcentaje; }
    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }
}
