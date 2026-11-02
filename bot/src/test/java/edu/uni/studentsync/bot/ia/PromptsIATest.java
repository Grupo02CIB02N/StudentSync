package edu.uni.studentsync.bot.ia;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import edu.uni.studentsync.bot.interpretacion.Interpretacion;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Esquema que se envía a Gemini y lectura de su respuesta (sin red). */
class PromptsIATest {

    @Test
    void elEsquemaPideLaHoraDeInicioAntesQueLaDeFin() {
        JsonObject item = PromptsIA.esquema().getAsJsonObject("properties")
                .getAsJsonObject("items").getAsJsonObject("items");
        List<String> orden = new ArrayList<>();
        JsonArray ordenJson = item.getAsJsonArray("propertyOrdering");
        ordenJson.forEach(e -> orden.add(e.getAsString()));
        assertTrue(orden.indexOf("hi") < orden.indexOf("hf"));
        // cada campo del esquema tiene su lugar en el orden
        assertEquals(item.getAsJsonObject("properties").keySet(), new HashSet<>(orden));
    }

    @Test
    void lasHorasInvertidasSeOrdenanAlLeerLaRespuesta() {
        Interpretacion i = new Gson().fromJson(
                "{\"items\":[{\"t\":\"clase\",\"ti\":\"Seguridad\",\"l\":\"Q4-001A\",\"hi\":\"15:00\",\"hf\":\"13:00\"}]}",
                Interpretacion.class);
        assertEquals(1, i.ordenarHoras());
        assertEquals("13:00", i.items.get(0).horaInicio);
        assertEquals("15:00", i.items.get(0).horaFin);
        assertEquals("Q4-001A", i.items.get(0).lugar);
    }
}
