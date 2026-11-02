package edu.uni.studentsync.datos;

import edu.uni.studentsync.modelo.Categoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de integración de CategoriaDAO (requieren SQL Server; ver PruebaIntegracionBD). */
class CategoriaDAOTest extends PruebaIntegracionBD {

    private final CategoriaDAO dao = new CategoriaDAO();
    private int idUsuario;

    @BeforeEach
    void crearUsuario() throws SQLException {
        idUsuario = new UsuarioDAO().registrar("prueba_cat", "Prueba", "prueba.cat@uni.pe", "clave123".toCharArray());
    }

    @Test
    void registrarListarYBuscarPorNombreSinDistinguirMayusculas() throws SQLException {
        int id = dao.registrar(new Categoria(0, idUsuario, "Comida", Categoria.Ambito.Finanzas, null));
        dao.registrar(new Categoria(0, idUsuario, "Universidad", Categoria.Ambito.Actividad, "#112233"));

        List<Categoria> finanzas = dao.listar(idUsuario, Categoria.Ambito.Finanzas);
        assertEquals(1, finanzas.size());
        assertEquals("#4A6FA5", finanzas.get(0).getColor(), "color por defecto");
        assertEquals(id, dao.buscarIdPorNombre(idUsuario, Categoria.Ambito.Finanzas, "comida"));
        assertNull(dao.buscarIdPorNombre(idUsuario, Categoria.Ambito.Actividad, "Comida"), "otro ámbito");
        assertEquals(List.of("Comida", "Universidad"), dao.nombres(idUsuario));
    }

    @Test
    void unUsuarioNoVeLasCategoriasDeOtro() throws SQLException {
        assertTrue(dao.listar(idUsuario, Categoria.Ambito.Finanzas).isEmpty());
        assertNull(dao.buscarIdPorNombre(idUsuario, Categoria.Ambito.Finanzas, "Comida"));
    }
}
