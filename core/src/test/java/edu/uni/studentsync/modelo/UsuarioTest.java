package edu.uni.studentsync.modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Validaciones del formulario de Registro (HU-01). */
class UsuarioTest {

    private static String validar(String usuario, String email, String clave, String confirmacion) {
        return Usuario.validarRegistro(usuario, "Kevin", email, clave.toCharArray(), confirmacion.toCharArray());
    }

    @Test
    void aceptaDatosCorrectos() {
        assertNull(validar("kevin.h", "kevin@uni.pe", "secreta123", "secreta123"));
    }

    @Test
    void rechazaCadaDatoInvalidoConUnMensajeClaro() {
        assertEquals("Complete todos los campos.", validar(" ", "kevin@uni.pe", "secreta123", "secreta123"));
        assertEquals("Ingrese un correo válido.", validar("kevin", "kevin@uni", "secreta123", "secreta123"));
        assertEquals("La contraseña debe tener al menos 8 caracteres.", validar("kevin", "kevin@uni.pe", "corta", "corta"));
        assertEquals("Las contraseñas no coinciden.", validar("kevin", "kevin@uni.pe", "secreta123", "secreta124"));
    }

    @Test
    void rechazaUsuariosConEspaciosOSimbolos() {
        String esperado = "El usuario debe tener de 3 a 30 caracteres: letras, números, punto o guion bajo.";
        assertEquals(esperado, validar("kevin h", "kevin@uni.pe", "secreta123", "secreta123"));
        assertEquals(esperado, validar("ab", "kevin@uni.pe", "secreta123", "secreta123"));
        assertEquals(esperado, validar("k'; DROP--", "kevin@uni.pe", "secreta123", "secreta123"));
    }
}
