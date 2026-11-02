package edu.uni.studentsync.modelo;

import edu.uni.studentsync.modelo.CapturaBot.Procesador;
import edu.uni.studentsync.modelo.CapturaBot.TipoEntrada;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Reglas del modelo CapturaBot, iguales a los CHECK de la tabla. */
class CapturaBotTest {

    private static final String JSON = "{\"t\":\"gasto\",\"m\":12.5}";

    @Test
    void unaCapturaNuevaEmpiezaPendiente() {
        CapturaBot c = new CapturaBot(1, TipoEntrada.Texto, null, "gasto 12.50", JSON, Procesador.Local, 0, 0);
        assertEquals(CapturaBot.Estado.Pendiente, c.getEstado());
    }

    @Test
    void rechazaTokensNegativosYJsonVacio() {
        assertThrows(IllegalArgumentException.class,
                () -> new CapturaBot(1, TipoEntrada.Imagen, "AQAD1", null, JSON, Procesador.IA, -1, 10));
        assertThrows(IllegalArgumentException.class,
                () -> new CapturaBot(1, TipoEntrada.Texto, null, "hola", " ", Procesador.Local, 0, 0));
    }

    @Test
    void recortaElTextoAlLargoDeLaColumna() {
        String largo = "a".repeat(CapturaBot.MAX_TEXTO + 50);
        CapturaBot c = new CapturaBot(1, TipoEntrada.Texto, null, largo, JSON, Procesador.IA, 100, 20);
        assertEquals(CapturaBot.MAX_TEXTO, c.getTextoUsuario().length());
    }
}
