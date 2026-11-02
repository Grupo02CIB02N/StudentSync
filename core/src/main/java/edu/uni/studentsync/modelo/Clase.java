package edu.uni.studentsync.modelo;

import java.time.LocalDateTime;

/** Sesión de clase de un curso; suele repetirse cada semana. */
public class Clase extends Actividad {

    private String aula;
    private String docente;

    public Clase(int idUsuario, String curso, LocalDateTime inicio, LocalDateTime fin, String aula, String docente) {
        super(idUsuario, curso, inicio, fin);
        this.aula = aula;
        this.docente = docente;
    }

    @Override
    public String getTipo() { return "Clase"; }

    @Override
    public String resumen() {
        return aula == null || aula.isBlank() ? super.resumen() : super.resumen() + " · Aula " + aula;
    }

    public String getAula() { return aula; }
    public String getDocente() { return docente; }
}
