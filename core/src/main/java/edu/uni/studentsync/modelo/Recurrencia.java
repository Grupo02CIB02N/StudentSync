package edu.uni.studentsync.modelo;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Patrón de repetición de una actividad (tabla Recurrencia).
 * Los días de la semana se guardan como máscara de bits: Lun=1, Mar=2, Mié=4 … Dom=64.
 */
public class Recurrencia {

    /** Frecuencia de repetición (CHECK frecuencia). */
    public enum Frecuencia { Diaria, Semanal, Mensual }

    private int idRecurrencia;
    private final Frecuencia frecuencia;
    private final int intervalo;
    private final Integer diasSemana;
    private final LocalDate fechaFin;

    public Recurrencia(Frecuencia frecuencia, int intervalo, Integer diasSemana, LocalDate fechaFin) {
        if (frecuencia == null || intervalo < 1) {
            throw new IllegalArgumentException("La frecuencia es obligatoria y el intervalo debe ser al menos 1.");
        }
        if (frecuencia == Frecuencia.Semanal && (diasSemana == null || diasSemana < 1 || diasSemana > 127)) {
            throw new IllegalArgumentException("Elija al menos un día de la semana.");
        }
        this.frecuencia = frecuencia;
        this.intervalo = intervalo;
        this.diasSemana = frecuencia == Frecuencia.Semanal ? diasSemana : null;
        this.fechaFin = fechaFin;
    }

    /** Recurrencia semanal en los días indicados hasta la fecha fin (incluida). */
    public static Recurrencia semanal(Set<DayOfWeek> dias, LocalDate fechaFin) {
        int mascara = 0;
        for (DayOfWeek d : dias) {
            mascara |= bit(d);
        }
        return new Recurrencia(Frecuencia.Semanal, 1, mascara, fechaFin);
    }

    /**
     * Fechas en que ocurre una serie que empieza en inicioSerie, dentro de [desde, hasta]
     * y sin pasar de fechaFin.
     */
    public List<LocalDate> fechasEntre(LocalDate inicioSerie, LocalDate desde, LocalDate hasta) {
        LocalDate limite = fechaFin != null && fechaFin.isBefore(hasta) ? fechaFin : hasta;
        LocalDate d = desde.isAfter(inicioSerie) ? desde : inicioSerie;
        List<LocalDate> fechas = new ArrayList<>();
        for (; !d.isAfter(limite); d = d.plusDays(1)) {
            if (ocurreEn(inicioSerie, d)) {
                fechas.add(d);
            }
        }
        return fechas;
    }

    private boolean ocurreEn(LocalDate inicioSerie, LocalDate d) {
        return switch (frecuencia) {
            case Diaria -> ChronoUnit.DAYS.between(inicioSerie, d) % intervalo == 0;
            case Semanal -> (diasSemana & bit(d.getDayOfWeek())) != 0
                    && ChronoUnit.WEEKS.between(lunesDe(inicioSerie), lunesDe(d)) % intervalo == 0;
            case Mensual -> d.getDayOfMonth() == inicioSerie.getDayOfMonth()
                    && ChronoUnit.MONTHS.between(inicioSerie.withDayOfMonth(1), d.withDayOfMonth(1)) % intervalo == 0;
        };
    }

    /** Días marcados en la máscara (vacío si no es semanal). */
    public Set<DayOfWeek> getDias() {
        Set<DayOfWeek> dias = EnumSet.noneOf(DayOfWeek.class);
        if (diasSemana != null) {
            for (DayOfWeek d : DayOfWeek.values()) {
                if ((diasSemana & bit(d)) != 0) {
                    dias.add(d);
                }
            }
        }
        return dias;
    }

    private static int bit(DayOfWeek d) { return 1 << (d.getValue() - 1); }

    private static LocalDate lunesDe(LocalDate d) { return d.minusDays(d.getDayOfWeek().getValue() - 1L); }

    public int getIdRecurrencia() { return idRecurrencia; }
    public void setIdRecurrencia(int idRecurrencia) { this.idRecurrencia = idRecurrencia; }
    public Frecuencia getFrecuencia() { return frecuencia; }
    public int getIntervalo() { return intervalo; }
    public Integer getDiasSemana() { return diasSemana; }
    public LocalDate getFechaFin() { return fechaFin; }
}
