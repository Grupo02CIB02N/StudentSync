package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.UsuarioDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;

/** Controlador de Login.fxml (Guías 4 y 5). */
public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void onIngresar() {
        String usuario = txtUsuario.getText().trim();
        char[] clave = txtPassword.getText().toCharArray();

        if (usuario.isEmpty() || clave.length == 0) {
            lblMensaje.setText("Ingrese usuario y contraseña.");
            return;
        }
        try {
            Usuario u = usuarioDAO.autenticar(usuario, clave);
            if (u == null) {
                lblMensaje.setText("Usuario o contraseña incorrectos.");
                return;
            }
            Sesion.iniciar(u);
            irAPrincipal();
        } catch (SQLException ex) {
            lblMensaje.setText("No se pudo conectar a la base de datos.");
            ex.printStackTrace(); // el detalle va a la consola, no a la pantalla
        } catch (IOException | RuntimeException ex) {
            lblMensaje.setText("Ocurrió un error inesperado.");
            ex.printStackTrace();
        } finally {
            Arrays.fill(clave, '\0');
            txtPassword.clear();
        }
    }

    @FXML
    private void onCrearCuenta() {
        try {
            MainApp.cambiarEscena(txtUsuario.getScene().getWindow(), "Registro.fxml", 420, 520, "StudentSync · Crear cuenta");
        } catch (IOException ex) {
            lblMensaje.setText("Ocurrió un error inesperado.");
            ex.printStackTrace();
        }
    }

    private void irAPrincipal() throws IOException {
        MainApp.cambiarEscena(txtUsuario.getScene().getWindow(), "Principal.fxml", 1100, 700, "StudentSync");
    }
}
