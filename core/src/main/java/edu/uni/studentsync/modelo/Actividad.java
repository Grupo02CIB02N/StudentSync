package edu.uni.studentsync.modelo;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Actividad con hora de inicio y fin. Superclase de Clase, Examen y Evento
 * (Guía 3: herencia aplicada al dominio del proyecto).
 */
public abstract class Actividad {

    private int idActividad;
    private final int idUsuario;
    private String titulo;
    private LocalDateTime inicio;
    private LocalDateTime fin;
    private Integer idCategoria;
    private Integer idRecurrencia;
    private Integer recordatorioMin;
    private Origen origen = Origen.Manual;
    private String color; // #RRGGBB, o null para el color automático por curso

    protected Actividad(int idUsuario, String titulo, LocalDateTime inicio, LocalDateTime fin) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título es obligatorio.");
        }
        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la de inicio.");
        }
        this.idUsuario = idUsuario;
        this.titulo = titulo.trim();
        this.inicio = inicio;
        this.fin = fin;
    }

    /** Valor de la columna tipo: 'Clase', 'Examen' o 'Evento'. */
    public abstract String getTipo();

    /** Texto breve para listas y mensajes del bot. */
    public String resumen() {
        return getTipo() + " · " + titulo + " · " + inicio.toLocalDate() + " "
                + inicio.toLocalTime() + "–" + fin.toLocalTime();
    }

    public Duration duracion() { return Duration.between(inicio, fin); }

    /** Indica si la actividad pertenece a una serie que se repite. */
    public boolean esRecurrente() { return idRecurrencia != null; }

    /**
     * Copia de esta actividad en otra fecha, con la misma hora y duración.
     * Se usa para mostrar cada ocurrencia de una serie; conserva el id de la serie.
     */
    public Actividad ocurrenciaEn(LocalDate fecha) {
        LocalDateTime nuevoInicio = fecha.atTime(inicio.toLocalTime());
        Actividad copia = copiar(nuevoInicio, nuevoInicio.plus(duracion()));
        copia.idActividad = idActividad;
        copia.idCategoria = idCategoria;
        copia.idRecurrencia = idRecurrencia;
        copia.recordatorioMin = recordatorioMin;
        copia.origen = origen;
        copia.color = color;
        return copia;
    }

    /** Cada subclase crea una copia de sí misma con otro horario (polimorfismo). */
    protected abstract Actividad copiar(LocalDateTime inicio, LocalDateTime fin);

    public int getIdActividad() { return idActividad; }
    public void setIdActividad(int idActividad) { this.idActividad = idActividad; }
    public int getIdUsuario() { return idUsuario; }
    public String getTitulo() { return titulo; }
    public LocalDateTime getInicio() { return inicio; }
    public LocalDateTime getFin() { return fin; }
    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }
    public Integer getIdRecurrencia() { return idRecurrencia; }
    public void setIdRecurrencia(Integer idRecurrencia) { this.idRecurrencia = idRecurrencia; }
    public Integer getRecordatorioMin() { return recordatorioMin; }

    /** Minutos de anticipación del recordatorio (0 a 10080 = una semana), o null sin recordatorio. */
    public void setRecordatorioMin(Integer recordatorioMin) {
        if (recordatorioMin != null && (recordatorioMin < 0 || recordatorioMin > 10080)) {
            throw new IllegalArgumentException("El recordatorio debe estar entre 0 minutos y una semana.");
        }
        this.recordatorioMin = recordatorioMin;
    }
    public Origen getOrigen() { return origen; }
    public void setOrigen(Origen origen) { this.origen = origen; }
    public String getColor() { return color; }

    /** Color propio en formato #RRGGBB (mismo CHECK que la tabla), o null para el automático. */
    public void setColor(String color) {
        if (color != null && !color.matches("#[0-9A-Fa-f]{6}")) {
            throw new IllegalArgumentException("El color debe tener el formato #RRGGBB.");
        }
        this.color = color == null ? null : color.toUpperCase();
    }
}
