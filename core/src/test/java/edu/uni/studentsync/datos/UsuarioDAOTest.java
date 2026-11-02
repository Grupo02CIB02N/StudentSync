package edu.uni.studentsync.datos;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de integración de UsuarioDAO (requieren SQL Server; ver PruebaIntegracionBD). */
class UsuarioDAOTest extends PruebaIntegracionBD {

    private final UsuarioDAO dao = new UsuarioDAO();

    @Test
    void existeDetectaUsuarioOCorreoYaRegistrados() throws SQLException {
        dao.registrar("prueba_existe", "Prueba", "prueba.existe@uni.pe", "clave123".toCharArray());

        assertTrue(dao.existe("prueba_existe", "otro@uni.pe"), "mismo usuario");
        assertTrue(dao.existe("otro_usuario", "prueba.existe@uni.pe"), "mismo correo");
        assertFalse(dao.existe("otro_usuario", "otro@uni.pe"), "ninguno repetido");
    }

    @Test
    void registrarYAutenticarConLaClaveCorrecta() throws SQLException {
        dao.registrar("prueba_login", "Prueba", "prueba.login@uni.pe", "clave123".toCharArray());

        assertNotNull(dao.autenticar("prueba_login", "clave123".toCharArray()));
        assertNull(dao.autenticar("prueba_login", "otra".toCharArray()));
    }
}
