package edu.uni.studentsync.desktop.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Controlador de VincularTelegram.fxml: muestra el código de vinculación (HU-08). */
public class VincularTelegramController {

    private static final int MINUTOS_VIGENCIA = 10;

    @FXML private Label lblCodigo;
    @FXML private Label lblVence;
    @FXML private Button btnCopiar;

    /** Muestra el mensaje que el usuario debe enviar al bot y la hora en que vence el código. */
    public void preparar(String codigo) {
        lblCodigo.setText("/vincular " + codigo);
        lblVence.setText("Vence a las " + LocalTime.now().plusMinutes(MINUTOS_VIGENCIA).format(DateTimeFormatter.ofPattern("HH:mm"))
                + " (" + MINUTOS_VIGENCIA + " minutos).");
    }

    @FXML
    private void onCopiar() {
        ClipboardContent contenido = new ClipboardContent();
        contenido.putString(lblCodigo.getText());
        Clipboard.getSystemClipboard().setContent(contenido);
        btnCopiar.setText("¡Copiado!");
    }

    @FXML
    private void onCerrar() { ((Stage) lblCodigo.getScene().getWindow()).close(); }
}
