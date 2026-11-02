package edu.uni.studentsync.seguridad;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Casos de prueba de RNF-01 (contraseñas con hash y sal). */
class SeguridadTest {

    @Test
    void verificaLaClaveCorrectaYRechazaLaIncorrecta() {
        String sal = Seguridad.generarSal();
        String hash = Seguridad.hashClave("secreta123".toCharArray(), sal);
        assertTrue(Seguridad.verificarClave("secreta123".toCharArray(), sal, hash));
        assertFalse(Seguridad.verificarClave("secreta124".toCharArray(), sal, hash));
    }

    @Test
    void mismaClaveConDistintaSalProduceHashesDistintos() {
        String hash1 = Seguridad.hashClave("igual".toCharArray(), Seguridad.generarSal());
        String hash2 = Seguridad.hashClave("igual".toCharArray(), Seguridad.generarSal());
        assertNotEquals(hash1, hash2);
    }

    @Test
    void coincideConElUsuarioDePruebaDeDatosSql() {
        // Valores de database/02_datos.sql: confirma que el hash del script es compatible con Java.
        assertTrue(Seguridad.verificarClave("demo2026".toCharArray(),
                "vMJSaBIBKcL7zzE0YH2AbA==", "OfNvkpyUwqIOZD2cDMDfAmTZLkIeyDTDuDCW9k0A1ow="));
    }
}
