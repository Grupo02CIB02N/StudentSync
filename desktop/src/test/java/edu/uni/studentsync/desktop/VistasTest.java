package edu.uni.studentsync.desktop;

import edu.uni.studentsync.datos.ConexionBD;
import edu.uni.studentsync.modelo.Usuario;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Prueba de humo: cada vista FXML carga sin errores con su controlador (campos fx:id, métodos onAction
 * y consultas iniciales). Necesita pantalla y SQL Server; si falta alguno, se omite (por ejemplo, en la CI).
 */
class VistasTest {

    private static boolean disponible;

    @BeforeAll
    static void iniciarJavaFX() {
        try {
            disponible = ConexionBD.obtener().isValid(5);
            Platform.startup(() -> { });
        } catch (IllegalStateException ex) {
            // JavaFX ya estaba iniciado o falta config.properties: se decide por la conexión
        } catch (Exception | Error ex) {
            disponible = false; // sin BD o sin pantalla
        }
        Sesion.iniciar(new Usuario(1, "demo", "Estudiante Demo", "demo@studentsync.test"));
    }

    @AfterAll
    static void cerrarSesion() {
        Sesion.cerrar();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Login.fxml", "Registro.fxml", "Principal.fxml", "Resumen.fxml", "Horarios.fxml",
            "Tareas.fxml", "Finanzas.fxml", "MovimientoForm.fxml", "ActividadForm.fxml", "GastosFijos.fxml",
            "Deudas.fxml", "Presupuestos.fxml", "VincularTelegram.fxml"})
    void laVistaCargaSinErrores(String vista) throws Exception {
        assumeTrue(disponible, "Sin pantalla o sin SQL Server: prueba de vistas omitida");
        CompletableFuture<Object> resultado = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                resultado.complete(FXMLLoader.load(MainApp.class.getResource(MainApp.RUTA_VISTAS + vista)));
            } catch (Exception ex) {
                resultado.completeExceptionally(ex);
            }
        });
        assertNotNull(resultado.get(20, TimeUnit.SECONDS));
    }
}
