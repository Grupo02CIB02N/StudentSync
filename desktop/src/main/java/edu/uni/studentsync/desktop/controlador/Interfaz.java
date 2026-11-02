package edu.uni.studentsync.desktop.controlador;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.math.BigDecimal;

/** Utilidades comunes de los controladores: formato de soles, confirmaciones y errores genéricos. */
final class Interfaz {

    private Interfaz() { }

    static String soles(BigDecimal monto) {
        return "S/ " + monto.setScale(2);
    }

    /** Valor de texto para una columna de TableView (vacío si es null). */
    static SimpleStringProperty texto(Object valor) {
        return new SimpleStringProperty(valor == null ? "" : valor.toString());
    }

    /** Pregunta sí/no; devuelve true si el usuario eligió sí. */
    static boolean confirmar(String pregunta) {
        return new Alert(Alert.AlertType.CONFIRMATION, pregunta, ButtonType.YES, ButtonType.NO)
                .showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /** Muestra un mensaje genérico al usuario y deja el detalle en la consola. */
    static void error(String mensaje, Exception ex) {
        ex.printStackTrace(); // el detalle va a la consola, no a la pantalla
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }

    static void aviso(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }
}
