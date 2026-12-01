package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.ActividadDAO;
import edu.uni.studentsync.datos.CategoriaDAO;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Categoria;
import edu.uni.studentsync.modelo.Clase;
import edu.uni.studentsync.modelo.Evento;
import edu.uni.studentsync.modelo.Examen;
import edu.uni.studentsync.modelo.Recurrencia;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Controlador de ActividadForm.fxml: registra una clase, examen o evento, con repetición semanal opcional (HU-03, HU-04). */
public class ActividadFormController {

    private static final Map<String, Integer> RECORDATORIOS = new LinkedHashMap<>();
    private static final String[] LETRAS_DIAS = {"L", "M", "X", "J", "V", "S", "D"};
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    static {
        RECORDATORIOS.put("Sin recordatorio", null);
        RECORDATORIOS.put("10 minutos antes", 10);
        RECORDATORIOS.put("30 minutos antes", 30);
        RECORDATORIOS.put("1 hora antes", 60);
        RECORDATORIOS.put("1 día antes", 1440);
    }

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtTitulo;
    @FXML private Label lblCurso;
    @FXML private TextField txtCurso;
    @FXML private TextField txtLugar;
    @FXML private Label lblDocente;
    @FXML private TextField txtDocente;
    @FXML private Label lblPeso;
    @FXML private TextField txtPeso;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtInicio;
    @FXML private TextField txtFin;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private ComboBox<String> cbRecordatorio;
    @FXML private CheckBox chkColorAuto;
    @FXML private ColorPicker cpColor;
    @FXML private CheckBox chkRepetir;
    @FXML private VBox panelRepetir;
    @FXML private HBox boxDias;
    @FXML private DatePicker dpRepetirHasta;
    @FXML private Label lblMensaje;

    @FXML private Button btnEliminar;

    private final CheckBox[] casillasDias = new CheckBox[7];
    private boolean guardado;
    private Actividad editando; // null si es una actividad nueva

    @FXML
    private void initialize() {
        cbTipo.getItems().setAll("Clase", "Examen", "Evento");
        cbTipo.valueProperty().addListener((obs, antes, tipo) -> mostrarCamposDe(tipo));
        cbRecordatorio.getItems().setAll(RECORDATORIOS.keySet());
        cbRecordatorio.setValue("30 minutos antes");
        cpColor.disableProperty().bind(chkColorAuto.selectedProperty());
        cpColor.setValue(Color.web(ColoresActividad.PALETA[0]));
        for (int i = 0; i < 7; i++) {
            casillasDias[i] = new CheckBox(LETRAS_DIAS[i]);
            boxDias.getChildren().add(casillasDias[i]);
        }
    }

    /** Prepara el formulario para una actividad nueva en la fecha indicada. */
    public void preparar(LocalDate fecha) {
        cbTipo.setValue("Clase");
        dpFecha.setValue(fecha);
        dpRepetirHasta.setValue(fecha.plusWeeks(16)); // un ciclo académico aproximado
        casillasDias[fecha.getDayOfWeek().getValue() - 1].setSelected(true);
        try {
            cbCategoria.getItems().setAll(new CategoriaDAO().listar(Sesion.getUsuario().getIdUsuario(), Categoria.Ambito.Actividad));
        } catch (SQLException ex) {
            lblMensaje.setText("No se pudieron cargar las categorías.");
            ex.printStackTrace();
        }
    }

    /** Prepara el formulario para una actividad nueva en la fecha y la hora de inicio indicadas (fin: una hora después). */
    public void preparar(LocalDate fecha, LocalTime horaInicio) {
        preparar(fecha);
        if (horaInicio != null) {
            txtInicio.setText(horaInicio.format(FORMATO_HORA));
            txtFin.setText(finPorDefecto(horaInicio).format(FORMATO_HORA));
        }
    }

    /** Hora de fin propuesta: una hora después del inicio, sin pasar de las 23:59 (la actividad es de un solo día). */
    static LocalTime finPorDefecto(LocalTime inicio) {
        LocalTime fin = inicio.plusHours(1);
        return fin.isAfter(inicio) ? fin : LocalTime.of(23, 59);
    }

    /**
     * Prepara el formulario para editar una actividad guardada (para una serie, su primera
     * ocurrencia y su patrón; los cambios se aplican a toda la serie).
     */
    public void prepararEdicion(Actividad original, Recurrencia recurrencia) {
        preparar(original.getInicio().toLocalDate());
        editando = original;
        lblTitulo.setText(original.esRecurrente() ? "Editar actividad (toda la serie)" : "Editar actividad");
        btnEliminar.setVisible(true);
        btnEliminar.setManaged(true);
        cbTipo.setValue(original.getTipo());
        txtTitulo.setText(original.getTitulo());
        txtInicio.setText(original.getInicio().toLocalTime().toString());
        txtFin.setText(original.getFin().toLocalTime().toString());
        switch (original) {
            case Clase c -> { txtCurso.setText(c.getCurso()); txtLugar.setText(c.getAula()); txtDocente.setText(c.getDocente()); }
            case Examen e -> {
                txtCurso.setText(e.getCurso());
                txtLugar.setText(e.getLugar());
                txtPeso.setText(e.getPesoPorcentaje() == null ? "" : e.getPesoPorcentaje().toString());
            }
            case Evento ev -> txtLugar.setText(ev.getLugar());
            default -> { }
        }
        cbCategoria.getItems().stream().filter(c -> Integer.valueOf(c.getIdCategoria()).equals(original.getIdCategoria()))
                .findFirst().ifPresent(cbCategoria::setValue);
        RECORDATORIOS.forEach((texto, minutos) -> {
            if (Objects.equals(minutos, original.getRecordatorioMin())) {
                cbRecordatorio.setValue(texto);
            }
        });
        chkColorAuto.setSelected(original.getColor() == null);
        cpColor.setValue(Color.web(ColoresActividad.colorDe(original))); // punto de partida si lo cambia
        if (recurrencia != null) {
            chkRepetir.setSelected(true);
            panelRepetir.setDisable(false);
            for (int i = 0; i < 7; i++) {
                casillasDias[i].setSelected(recurrencia.getDias().contains(DayOfWeek.of(i + 1)));
            }
            dpRepetirHasta.setValue(recurrencia.getFechaFin());
        }
    }

    public boolean isGuardado() { return guardado; }

    @FXML
    private void onRepetir() { panelRepetir.setDisable(!chkRepetir.isSelected()); }

    @FXML
    private void onEliminar() {
        String que = editando.esRecurrente() ? "todas las fechas de \"" + editando.getTitulo() + "\"" : "\"" + editando.getTitulo() + "\"";
        if (!Interfaz.confirmar("¿Eliminar " + que + "?")) {
            return;
        }
        try {
            new ActividadDAO().eliminar(Sesion.getUsuario().getIdUsuario(), editando.getIdActividad());
            guardado = true;
            cerrar();
        } catch (SQLException ex) {
            lblMensaje.setText("No se pudo eliminar. Intente nuevamente.");
            ex.printStackTrace();
        }
    }

    @FXML
    private void onGuardar() {
        try {
            ActividadDAO dao = new ActividadDAO();
            Recurrencia r = null;
            if (chkRepetir.isSelected()) {
                r = crearRecurrencia();
                List<LocalDate> fechas = r.fechasEntre(dpFecha.getValue(), dpFecha.getValue(), r.getFechaFin());
                if (fechas.isEmpty()) {
                    throw new IllegalArgumentException("Entre esas fechas no hay ningún día marcado.");
                }
                dpFecha.setValue(fechas.get(0)); // la serie empieza el primer día marcado
            }
            Actividad a = crearActividad();
            if (editando != null) {
                a.setIdActividad(editando.getIdActividad());
                a.setOrigen(editando.getOrigen());
                dao.actualizarConRecurrencia(a, r);
            } else if (r != null) {
                dao.registrarConRecurrencia(a, r);
            } else {
                dao.registrar(a);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException ex) {
            lblMensaje.setText(ex.getMessage()); // mensajes de validación pensados para el usuario
        } catch (SQLException ex) {
            lblMensaje.setText("No se pudo guardar. Intente nuevamente.");
            ex.printStackTrace();
        }
    }

    @FXML
    private void onCancelar() { cerrar(); }

    /** Crea la subclase según el tipo elegido; el modelo valida título y horario (CP-02). */
    private Actividad crearActividad() {
        if (dpFecha.getValue() == null) {
            throw new IllegalArgumentException("Elija la fecha.");
        }
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        LocalDateTime inicio = dpFecha.getValue().atTime(leerHora(txtInicio.getText(), "de inicio"));
        LocalDateTime fin = dpFecha.getValue().atTime(leerHora(txtFin.getText(), "de fin"));
        String titulo = txtTitulo.getText();
        Actividad a = switch (cbTipo.getValue()) {
            case "Clase" -> {
                Clase c = new Clase(idUsuario, titulo, inicio, fin, opcional(txtLugar), opcional(txtDocente));
                c.setCurso(opcional(txtCurso));
                yield c;
            }
            case "Examen" -> {
                Examen e = new Examen(idUsuario, titulo, opcional(txtCurso), inicio, fin);
                e.setLugar(opcional(txtLugar));
                e.setPesoPorcentaje(leerPeso(txtPeso.getText()));
                yield e;
            }
            default -> new Evento(idUsuario, titulo, inicio, fin, opcional(txtLugar));
        };
        a.setIdCategoria(cbCategoria.getValue() == null ? null : cbCategoria.getValue().getIdCategoria());
        a.setRecordatorioMin(RECORDATORIOS.get(cbRecordatorio.getValue()));
        a.setColor(chkColorAuto.isSelected() || cpColor.getValue() == null ? null : ColoresActividad.aHex(cpColor.getValue()));
        return a;
    }

    private Recurrencia crearRecurrencia() {
        Set<DayOfWeek> dias = EnumSet.noneOf(DayOfWeek.class);
        for (int i = 0; i < 7; i++) {
            if (casillasDias[i].isSelected()) {
                dias.add(DayOfWeek.of(i + 1));
            }
        }
        LocalDate hasta = dpRepetirHasta.getValue();
        if (hasta == null || hasta.isBefore(dpFecha.getValue())) {
            throw new IllegalArgumentException("La fecha final de la repetición debe ser posterior a la fecha de inicio.");
        }
        return Recurrencia.semanal(dias, hasta);
    }

    private void mostrarCamposDe(String tipo) {
        boolean esClase = "Clase".equals(tipo);
        boolean esExamen = "Examen".equals(tipo);
        lblCurso.setVisible(esClase || esExamen);
        txtCurso.setVisible(esClase || esExamen);
        lblDocente.setVisible(esClase);
        txtDocente.setVisible(esClase);
        lblPeso.setVisible(esExamen);
        txtPeso.setVisible(esExamen);
    }

    /** Lee una hora escrita como "8", "8:30" o "08:30". */
    static LocalTime leerHora(String texto, String cual) {
        String limpio = texto == null ? "" : texto.trim();
        if (!limpio.matches("\\d{1,2}(:\\d{2})?")) {
            throw new IllegalArgumentException("Escriba la hora " + cual + " como 08:00.");
        }
        String[] partes = limpio.split(":");
        int hora = Integer.parseInt(partes[0]);
        int minuto = partes.length > 1 ? Integer.parseInt(partes[1]) : 0;
        if (hora > 23 || minuto > 59) {
            throw new IllegalArgumentException("La hora " + cual + " no es válida.");
        }
        return LocalTime.of(hora, minuto);
    }

    /** Peso del examen en la nota: vacío o un entero de 1 a 100. */
    static Integer leerPeso(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            int peso = Integer.parseInt(texto.trim().replace("%", ""));
            if (peso >= 1 && peso <= 100) {
                return peso;
            }
        } catch (NumberFormatException ex) {
            // se informa abajo con un mensaje claro
        }
        throw new IllegalArgumentException("El peso debe ser un número de 1 a 100.");
    }

    private static String opcional(TextField campo) {
        return campo.getText() == null || campo.getText().isBlank() ? null : campo.getText().trim();
    }

    private void cerrar() { ((Stage) txtTitulo.getScene().getWindow()).close(); }
}
