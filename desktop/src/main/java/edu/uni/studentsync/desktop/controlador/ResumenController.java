package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.MovimientoDAO;
import edu.uni.studentsync.desktop.Sesion;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.YearMonth;

/** Controlador de Resumen.fxml. Por ahora muestra el balance del mes (HU-07). */
public class ResumenController {

    @FXML private Label lblBalance;

    @FXML
    private void initialize() {
        try {
            BigDecimal balance = new MovimientoDAO().balanceDelMes(Sesion.getUsuario().getIdUsuario(), YearMonth.now());
            lblBalance.setText("S/ " + balance.setScale(2));
            lblBalance.setStyle(balance.signum() < 0 ? "-fx-text-fill: #b3261e;" : "-fx-text-fill: #1b6e3a;");
        } catch (SQLException ex) {
            lblBalance.setText("No disponible");
            ex.printStackTrace();
        }
    }
}
