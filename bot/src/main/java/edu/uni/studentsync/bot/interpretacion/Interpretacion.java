package edu.uni.studentsync.bot.interpretacion;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Lo que el bot entendió de un mensaje. Los nombres JSON son cortos a propósito:
 * cada carácter del esquema y de la respuesta de la IA cuesta tokens.
 */
public class Interpretacion {

    /** Un registro a crear: gasto, ingreso, clase, examen, evento o tarea. */
    public static class Item {
        @SerializedName("t")   public String tipo;
        @SerializedName("ti")  public String titulo;
        @SerializedName("m")   public Double monto;
        @SerializedName("f")   public String fecha;       // YYYY-MM-DD
        @SerializedName("hi")  public String horaInicio;  // HH:MM
        @SerializedName("hf")  public String horaFin;     // HH:MM
        @SerializedName("c")   public String curso;
        @SerializedName("cat") public String categoria;
        @SerializedName("rep") public String repite;      // días LMXJVSD si es semanal

        /** Línea legible para el mensaje de confirmación. */
        public String describir() {
            StringBuilder sb = new StringBuilder("• ").append(capitalizar(tipo)).append(": ").append(titulo);
            if (monto != null) sb.append(" · S/ ").append(String.format("%.2f", monto));
            if (curso != null && !curso.isBlank()) sb.append(" · ").append(curso);
            if (fecha != null) sb.append(" · ").append(fecha);
            if (horaInicio != null) sb.append(" ").append(horaInicio);
            if (horaFin != null) sb.append("–").append(horaFin);
            if (repite != null && !repite.isBlank()) sb.append(" · se repite ").append(repite);
            if (categoria != null && !categoria.isBlank()) sb.append(" · [").append(categoria).append("]");
            return sb.toString();
        }

        private static String capitalizar(String s) {
            return s == null || s.isEmpty() ? "?" : Character.toUpperCase(s.charAt(0)) + s.substring(1);
        }
    }

    @SerializedName("items") public List<Item> items = new ArrayList<>();
    @SerializedName("d")     public String duda;

    public boolean estaVacia() { return items == null || items.isEmpty(); }

    /** Texto completo que el bot muestra antes de pedir confirmación. */
    public String describir() {
        StringBuilder sb = new StringBuilder("Entendí esto:\n");
        items.forEach(i -> sb.append(i.describir()).append('\n'));
        if (duda != null && !duda.isBlank()) sb.append("\nNota: ").append(duda).append('\n');
        return sb.append("\n¿Lo registro? Responde sí o no.").toString();
    }
}
