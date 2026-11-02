package edu.uni.studentsync.datos;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de integración de VinculoTelegramDAO (requieren SQL Server; ver PruebaIntegracionBD). */
class VinculoTelegramDAOTest extends PruebaIntegracionBD {

    private static final long CHAT_PRUEBA = 900_000_001L;

    private final VinculoTelegramDAO dao = new VinculoTelegramDAO();
    private int idUsuario;

    @BeforeEach
    void crearUsuario() throws SQLException {
        idUsuario = new UsuarioDAO().registrar("prueba_tg", "Prueba", "prueba.tg@uni.pe", "clave123".toCharArray());
    }

    @Test
    void vincularConCodigoEnlazaChatYUsuarioEnAmbosSentidos() throws SQLException {
        String codigo = dao.generarCodigo(idUsuario);
        assertNull(dao.buscarChatPorUsuario(idUsuario), "con código pero sin vincular aún");

        assertTrue(dao.vincular(codigo.toLowerCase(), CHAT_PRUEBA));

        assertEquals(CHAT_PRUEBA, dao.buscarChatPorUsuario(idUsuario));
        assertEquals(idUsuario, dao.buscarUsuarioPorChat(CHAT_PRUEBA));
        assertFalse(dao.vincular(codigo, CHAT_PRUEBA + 1), "el código es de un solo uso");
    }
}
