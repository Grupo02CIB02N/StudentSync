package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.UsuarioDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.modelo.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;

/** Controlador de Registro.fxml: crea una cuenta nueva (HU-01). */
public class RegistroController {

    @FXML private TextField txtUsuario;
    @FXML private TextField txtNombres;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtClave;
    @FXML private PasswordField txtConfirmacion;
    @FXML private Label lblMensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void onRegistrar() {
        String usuario = txtUsuario.getText().trim();
        String nombres = txtNombres.getText().trim();
        String email = txtEmail.getText().trim().toLowerCase();
        char[] clave = txtClave.getText().toCharArray();
        char[] confirmacion = txtConfirmacion.getText().toCharArray();
        try {
            String error = Usuario.validarRegistro(usuario, nombres, email, clave, confirmacion);
            if (error != null) {
                lblMensaje.setText(error);
                return;
            }
            if (usuarioDAO.existe(usuario, email)) {
                lblMensaje.setText("El usuario o correo ya está registrado.");
                return;
            }
            usuarioDAO.registrar(usuario, nombres, email, clave);
            new Alert(Alert.AlertType.INFORMATION, "Cuenta creada. Ya puede iniciar sesión.").showAndWait();
            onVolver();
        } catch (SQLException ex) {
            lblMensaje.setText("No se pudo conectar a la base de datos.");
            ex.printStackTrace(); // el detalle va a la consola, no a la pantalla
        } finally {
            Arrays.fill(clave, '\0');
            Arrays.fill(confirmacion, '\0');
        }
    }

    @FXML
    private void onVolver() {
        try {
            MainApp.mostrarLogin(txtUsuario.getScene().getWindow());
        } catch (IOException ex) {
            lblMensaje.setText("Ocurrió un error inesperado.");
            ex.printStackTrace();
        }
    }
}
