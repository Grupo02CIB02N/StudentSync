package edu.uni.studentsync.bot;

import edu.uni.studentsync.bot.interpretacion.ConversorItems;
import edu.uni.studentsync.bot.interpretacion.Interpretacion;
import edu.uni.studentsync.datos.ActividadDAO;
import edu.uni.studentsync.datos.CategoriaDAO;
import edu.uni.studentsync.datos.ConexionBD;
import edu.uni.studentsync.datos.MovimientoDAO;
import edu.uni.studentsync.datos.TareaDAO;
import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Categoria;
import edu.uni.studentsync.modelo.Movimiento;
import edu.uni.studentsync.modelo.Recurrencia;
import edu.uni.studentsync.modelo.Tarea;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Registra lo que el usuario confirmó en el bot. Todos los ítems se guardan en una sola
 * transacción: si uno falla, no queda ninguno (prueba de transacción de la entrega).
 */
public class RegistradorBot {

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private final ActividadDAO actividadDAO = new ActividadDAO();
    private final TareaDAO tareaDAO = new TareaDAO();

    /**
     * Revisa los ítems antes de tocar la BD. Devuelve la lista de problemas para el usuario
     * (vacía si todos se pueden registrar).
     */
    public List<String> validar(Interpretacion interpretacion, int idUsuario, LocalDate hoy) {
        List<String> problemas = new ArrayList<>();
        for (Interpretacion.Item item : interpretacion.items) {
            try {
                ConversorItems.convertir(item, idUsuario, hoy);
            } catch (IllegalArgumentException ex) {
                problemas.add("• " + (item.titulo == null ? "(sin título)" : item.titulo) + ": " + ex.getMessage());
            }
        }
        return problemas;
    }

    /** Registra todos los ítems en una transacción y devuelve cuántos se guardaron. */
    public int registrar(Interpretacion interpretacion, int idUsuario, LocalDate hoy) throws SQLException {
        return ConexionBD.enTransaccion(con -> {
            int guardados = 0;
            for (Interpretacion.Item item : interpretacion.items) {
                registrarItem(item, ConversorItems.convertir(item, idUsuario, hoy), idUsuario);
                guardados++;
            }
            return guardados;
        });
    }

    private void registrarItem(Interpretacion.Item item, Object registro, int idUsuario) throws SQLException {
        switch (registro) {
            case Movimiento m -> {
                m.setIdCategoria(categoria(idUsuario, Categoria.Ambito.Finanzas, item.categoria));
                movimientoDAO.registrar(m);
            }
            case Tarea t -> {
                t.setIdCategoria(categoria(idUsuario, Categoria.Ambito.Actividad, item.categoria));
                tareaDAO.registrar(t);
            }
            case Actividad a -> {
                a.setIdCategoria(categoria(idUsuario, Categoria.Ambito.Actividad, item.categoria));
                Recurrencia r = ConversorItems.recurrencia(item, a.getInicio().toLocalDate());
                if (r == null) {
                    actividadDAO.registrar(a);
                } else {
                    actividadDAO.registrarConRecurrencia(a, r);
                }
            }
            default -> throw new IllegalArgumentException("Registro no soportado: " + registro);
        }
    }

    /** Id de la categoría por su nombre; null si el usuario no la tiene (se registra sin categoría). */
    private Integer categoria(int idUsuario, Categoria.Ambito ambito, String nombre) throws SQLException {
        return categoriaDAO.buscarIdPorNombre(idUsuario, ambito, nombre);
    }
}
