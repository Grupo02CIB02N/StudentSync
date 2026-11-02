package edu.uni.studentsync.desktop;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** El tema oscuro redefine todos los colores propios de estilos.css (sin pantalla ni BD). */
class TemaTest {

    private static final Pattern VARIABLE = Pattern.compile("(-color-[a-z-]+)\s*:");

    @Test
    void oscuroCssRedefineCadaVariableDeColor() throws IOException {
        Set<String> claras = variables("estilos.css");
        assertEquals(claras, variables("oscuro.css"), "cada -color-... del tema claro necesita su versión oscura");
    }

    private static Set<String> variables(String hoja) throws IOException {
        try (InputStream in = MainApp.class.getResourceAsStream(MainApp.RUTA_VISTAS + hoja)) {
            assertNotNull(in, hoja + " no existe");
            Matcher m = VARIABLE.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            Set<String> nombres = new TreeSet<>();
            while (m.find()) {
                nombres.add(m.group(1));
            }
            return nombres;
        }
    }
}
