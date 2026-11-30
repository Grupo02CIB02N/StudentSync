package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.ActividadDAO;
import edu.uni.studentsync.datos.RecurrenciaDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Recurrencia;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;

import java.io.IOException;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Controlador de Horarios.fxml: vistas semanal y mensual de actividades (HU-03, HU-04). */
public class HorariosController {

    private static final int HORA_INICIO = 6;
    private static final int HORA_FIN = 24;
    private static final double ALTO_HORA = 44;
    private static final int MAX_POR_DIA_EN_MES = 3;
    private static final Locale ES = Locale.of("es", "PE");
    private static final String[] DIAS = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private Label lblPeriodo;
    @FXML private ScrollPane scroll;
    @FXML private GridPane gridSemana;
    @FXML private GridPane gridMes;
    @FXML private ToggleButton tgSemana;
    @FXML private ToggleButton tgMes;

    /** Día de referencia: la vista semanal muestra su semana y la mensual su mes. */
    private LocalDate referencia = LocalDate.now();

    @FXML
    private void initialize() {
        gridSemana.getColumnConstraints().add(new ColumnConstraints(48));
        for (int i = 0; i < 7; i++) {
            gridSemana.getColumnConstraints().add(columnaFlexible());
            gridMes.getColumnConstraints().add(columnaFlexible());
        }
        for (int i = 0; i < 7; i++) { // cabecera + 6 semanas
            RowConstraints fila = i == 0 ? new RowConstraints() : new RowConstraints(80, 100, Double.MAX_VALUE);
            fila.setVgrow(i == 0 ? Priority.NEVER : Priority.ALWAYS);
            gridMes.getRowConstraints().add(fila);
        }
        cargar();
        // empieza mostrando las 8:00 (se aplica cuando la vista ya tiene tamaño)
        Platform.runLater(() -> {
            double recorrido = gridSemana.getHeight() - scroll.getViewportBounds().getHeight();
            if (recorrido > 0) {
                scroll.setVvalue(Math.min(1, (8 - HORA_INICIO) * ALTO_HORA / recorrido));
            }
        });
    }

    private boolean vistaMes() { return tgMes.isSelected(); }

    @FXML
    private void onCambiarVista() {
        if (!tgSemana.isSelected() && !tgMes.isSelected()) {
            tgSemana.setSelected(true); // siempre hay una vista elegida
        }
        scroll.setVisible(!vistaMes());
        scroll.setManaged(!vistaMes());
        gridMes.setVisible(vistaMes());
        gridMes.setManaged(vistaMes());
        cargar();
    }

    @FXML private void onHoy()       { referencia = LocalDate.now(); cargar(); }
    @FXML private void onAnterior()  { referencia = vistaMes() ? referencia.minusMonths(1) : referencia.minusWeeks(1); cargar(); }
    @FXML private void onSiguiente() { referencia = vistaMes() ? referencia.plusMonths(1) : referencia.plusWeeks(1); cargar(); }

    /** Abre la vista semanal en la semana que contiene a la fecha indicada. */
    public void irAFecha(LocalDate fecha) {
        if (fecha == null) {
            return;
        }
        referencia = fecha;
        tgSemana.setSelected(true);
        onCambiarVista();
    }

    @FXML
    private void onNuevaActividad() {
        abrirFormulario("Nueva actividad", f -> f.preparar(referencia));
    }

    /** Abre el formulario con los datos guardados de la actividad (si es una serie, toda la serie). */
    private void editar(Actividad ocurrencia) {
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        try {
            Actividad original = new ActividadDAO().buscar(idUsuario, ocurrencia.getIdActividad());
            if (original == null) {
                cargar();
                return;
            }
            Recurrencia r = new RecurrenciaDAO().buscarPorActividad(idUsuario, original.getIdActividad());
            abrirFormulario("Editar actividad", f -> f.prepararEdicion(original, r));
        } catch (SQLException ex) {
            Interfaz.error("No se pudo abrir la actividad.", ex);
        }
    }

    private void abrirFormulario(String titulo, Consumer<ActividadFormController> preparar) {
        try {
            ActividadFormController form = MainApp.abrirDialogo(gridSemana.getScene().getWindow(), "ActividadForm.fxml", titulo, preparar);
            if (form.isGuardado()) {
                cargar();
            }
        } catch (IOException ex) {
            Interfaz.error("No se pudo abrir el formulario.", ex);
        }
    }

    /** Vuelve a dibujar la vista elegida con las actividades del usuario. */
    private void cargar() {
        LocalDate desde = vistaMes() ? lunesDe(referencia.withDayOfMonth(1)) : lunesDe(referencia);
        LocalDate hasta = desde.plusDays(vistaMes() ? 42 : 7);
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        try {
            List<Actividad> actividades = new ActividadDAO().listarEntre(idUsuario, desde.atStartOfDay(), hasta.atStartOfDay());
            if (vistaMes()) {
                String mes = referencia.format(DateTimeFormatter.ofPattern("MMMM yyyy", ES));
                lblPeriodo.setText(Character.toUpperCase(mes.charAt(0)) + mes.substring(1));
                dibujarMes(desde, actividades);
            } else {
                lblPeriodo.setText(desde.getDayOfMonth() + " – " + desde.plusDays(6).format(DateTimeFormatter.ofPattern("d MMM yyyy", ES)));
                dibujarSemana(desde, actividades);
            }
        } catch (SQLException ex) {
            Interfaz.error("No se pudieron cargar las actividades.", ex);
        }
    }

    // ---------------------------------------------------------------- vista semanal

    private void dibujarSemana(LocalDate lunes, List<Actividad> actividades) {
        gridSemana.getChildren().clear();
        gridSemana.add(columnaHoras(), 0, 1);
        for (int i = 0; i < 7; i++) {
            LocalDate dia = lunes.plusDays(i);
            gridSemana.add(cabecera(DIAS[i] + " " + dia.getDayOfMonth(), dia.equals(LocalDate.now())), i + 1, 0);
            gridSemana.add(columnaDia(dia, actividades), i + 1, 1);
        }
    }

    private Pane columnaHoras() {
        Pane columna = new Pane();
        columna.setPrefHeight(alto());
        for (int h = HORA_INICIO; h < HORA_FIN; h++) {
            Label hora = new Label(String.format("%02d:00", h));
            hora.getStyleClass().add("hora");
            hora.setLayoutX(6);
            hora.setLayoutY((h - HORA_INICIO) * ALTO_HORA - 7);
            columna.getChildren().add(hora);
        }
        return columna;
    }

    /** Columna de un día: líneas de cada hora y un bloque por actividad, dividido en 2 (izq/der) si hay cruces (o en más, si se cruzan 3 o más). */
    private Pane columnaDia(LocalDate dia, List<Actividad> actividades) {
        Pane columna = new Pane();
        columna.setPrefHeight(alto());
        columna.getStyleClass().add("columna-dia");
        if (dia.equals(LocalDate.now())) {
            columna.getStyleClass().add("columna-dia-hoy");
        }
        for (int h = 0; h < HORA_FIN - HORA_INICIO; h++) {
            Line linea = new Line(0, h * ALTO_HORA, 0, h * ALTO_HORA);
            linea.endXProperty().bind(columna.widthProperty());
            linea.getStyleClass().add("linea-hora");
            columna.getChildren().add(linea);
        }
        List<Actividad> delDia = delDia(actividades, dia);
        List<Integer> carriles = asignarCarriles(delDia);
        for (int i = 0; i < delDia.size(); i++) {
            Actividad a = delDia.get(i);
            boolean cruce = tieneCruce(a, delDia);
            int carril = cruce ? carriles.get(i) : 0;
            int totalCarriles = cruce ? carrilesDelCruce(i, delDia, carriles) : 1;
            columna.getChildren().add(bloque(a, columna, carril, totalCarriles, cruce));
        }
        // doble clic en un hueco vacío crea una actividad en esa fecha y hora (los clics en bloques se consumen en pintar())
        columna.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && e.getButton() == MouseButton.PRIMARY) {
                LocalTime hora = horaEnPosicion(e.getY());
                abrirFormulario("Nueva actividad", f -> f.preparar(dia, hora));
            }
        });
        return columna;
    }

    /** Convierte la posición Y de la columna en una hora redondeada a intervalos de 30 minutos. */
    static LocalTime horaEnPosicion(double y) {
        int minutos = (int) Math.round((y / ALTO_HORA) * 60.0 / 30.0) * 30;
        int maxMinutos = (HORA_FIN - HORA_INICIO - 1) * 60;
        minutos = Math.max(0, Math.min(maxMinutos, minutos));
        return LocalTime.of(HORA_INICIO, 0).plusMinutes(minutos);
    }

    /** Carril de cada actividad: la primera columna libre cuando empieza (las listas vienen ordenadas por inicio). */
    static List<Integer> asignarCarriles(List<Actividad> delDia) {
        List<LocalDateTime> finDeCarril = new ArrayList<>();
        List<Integer> carriles = new ArrayList<>();
        for (Actividad a : delDia) {
            int carril = 0;
            while (carril < finDeCarril.size() && finDeCarril.get(carril).isAfter(a.getInicio())) {
                carril++;
            }
            if (carril == finDeCarril.size()) {
                finDeCarril.add(a.getFin());
            } else {
                finDeCarril.set(carril, a.getFin());
            }
            carriles.add(carril);
        }
        return carriles;
    }

    /**
     * En cuántas partes se divide el ancho para la actividad i y las que se le cruzan: 2 en el caso
     * común (izquierda y derecha) y más solo si se cruzan 3 o más a la vez, para que ninguna quede tapada.
     */
    static int carrilesDelCruce(int i, List<Actividad> delDia, List<Integer> carriles) {
        int maximo = carriles.get(i);
        for (int j = 0; j < delDia.size(); j++) {
            if (j != i && seCruzan(delDia.get(i), delDia.get(j))) {
                maximo = Math.max(maximo, carriles.get(j));
            }
        }
        return Math.max(2, maximo + 1);
    }

    /** Determina si dos actividades se superponen en el tiempo. */
    static boolean seCruzan(Actividad a, Actividad b) {
        return a.getInicio().isBefore(b.getFin()) && b.getInicio().isBefore(a.getFin());
    }

    /** Determina si una actividad tiene cruce de horario con alguna otra de la misma lista. */
    static boolean tieneCruce(Actividad a, List<Actividad> delDia) {
        for (Actividad otra : delDia) {
            if (otra != a && seCruzan(a, otra)) {
                return true;
            }
        }
        return false;
    }

    private VBox bloque(Actividad a, Pane columna, int carril, int totalCarriles, boolean tieneCruce) {
        double desde = Math.max(0, minutosDesdeInicio(a.getInicio()));
        double hasta = Math.min((HORA_FIN - HORA_INICIO) * 60.0, minutosDesdeInicio(a.getFin()));
        String prefijo = tieneCruce ? "⚠ " : "";
        Label titulo = new Label(prefijo + a.getTitulo());
        titulo.getStyleClass().add("bloque-titulo");
        Label horas = new Label(a.getInicio().format(FORMATO_HORA) + "–" + a.getFin().format(FORMATO_HORA));
        VBox bloque = new VBox(titulo, horas);
        pintar(bloque, a, tieneCruce);
        bloque.setLayoutY(desde * ALTO_HORA / 60);
        bloque.setPrefHeight(Math.max(18, (hasta - desde) * ALTO_HORA / 60 - 2));
        bloque.prefWidthProperty().bind(columna.widthProperty().divide(totalCarriles).subtract(4));
        bloque.layoutXProperty().bind(columna.widthProperty().divide(totalCarriles).multiply(carril).add(2));
        return bloque;
    }

    // ---------------------------------------------------------------- vista mensual

    /** Calendario de 6 semanas; un clic en un día abre su semana. */
    private void dibujarMes(LocalDate primerLunes, List<Actividad> actividades) {
        gridMes.getChildren().clear();
        for (int i = 0; i < 7; i++) {
            gridMes.add(cabecera(DIAS[i], false), i, 0);
        }
        for (int celda = 0; celda < 42; celda++) {
            LocalDate dia = primerLunes.plusDays(celda);
            gridMes.add(celdaMes(dia, delDia(actividades, dia)), celda % 7, celda / 7 + 1);
        }
    }

    private VBox celdaMes(LocalDate dia, List<Actividad> delDia) {
        Label numero = new Label(String.valueOf(dia.getDayOfMonth()));
        numero.getStyleClass().add(dia.getMonth() == referencia.getMonth() ? "dia-cabecera" : "texto-suave");
        if (dia.equals(LocalDate.now())) {
            numero.getStyleClass().add("dia-hoy");
        }
        VBox celda = new VBox(2, numero);
        celda.getStyleClass().add("celda-mes");
        for (int i = 0; i < Math.min(MAX_POR_DIA_EN_MES, delDia.size()); i++) {
            Actividad a = delDia.get(i);
            boolean tieneCruce = tieneCruce(a, delDia);
            String prefijo = tieneCruce ? "⚠ " : "";
            VBox item = new VBox(new Label(prefijo + a.getInicio().format(FORMATO_HORA) + " " + a.getTitulo()));
            pintar(item, a, tieneCruce);
            celda.getChildren().add(item);
        }
        if (delDia.size() > MAX_POR_DIA_EN_MES) {
            Label mas = new Label("+" + (delDia.size() - MAX_POR_DIA_EN_MES) + " más");
            mas.getStyleClass().add("enlace-mas"); // estilo de enlace con cursor de mano (estilos.css)
            Tooltip.install(mas, new Tooltip("Ver todas las actividades del día"));
            // abre la vista semanal de este día; se consume para que la celda no repita la acción
            mas.setOnMouseClicked(e -> {
                referencia = dia;
                tgSemana.setSelected(true);
                onCambiarVista();
                e.consume();
            });
            celda.getChildren().add(mas);
        }
        // los clics sobre una actividad los consume pintar() y los del "+N más" su propio manejador; el resto de la celda abre su semana
        celda.setOnMouseClicked(e -> {
            if (e.getClickCount() == 1) {
                referencia = dia;
                tgSemana.setSelected(true);
                onCambiarVista();
            }
        });
        return celda;
    }

    // ---------------------------------------------------------------- comunes

    /** Color de la actividad (rojo si hay cruce, propio o automático por curso), resumen al pasar el mouse y un solo clic para editar. */
    private void pintar(VBox bloque, Actividad a, boolean tieneCruce) {
        bloque.getStyleClass().add("bloque-actividad");
        String color;
        if (tieneCruce) {
            color = "#D32F2F"; // Rojo para alertar cruce de horario
            bloque.getStyleClass().add("bloque-cruce");
        } else {
            // el color viene del modelo y de la BD, validado como #RRGGBB (CHECK de Actividad)
            color = ColoresActividad.colorDe(a);
            if (ColoresActividad.esClaro(color)) {
                bloque.getStyleClass().add("bloque-claro"); // texto oscuro sobre colores claros
            }
        }
        bloque.setStyle("-fx-background-color: " + color + ";");
        String aviso = tieneCruce ? "⚠ ¡CRUCE DE HORARIO!\n" : "";
        Tooltip.install(bloque, new Tooltip(aviso + a.resumen() + (a.esRecurrente() ? "\n(se repite)" : "") + "\nClic para editar"));
        bloque.setOnMouseClicked(e -> {
            if (e.getClickCount() == 1) {
                editar(a);
            }
            // se consume siempre: en la vista mensual evita que el clic llegue a la celda y abra la semana
            e.consume();
        });
    }

    private static Node cabecera(String texto, boolean esHoy) {
        Label cabecera = new Label(texto);
        cabecera.getStyleClass().add("dia-cabecera");
        if (esHoy) {
            cabecera.getStyleClass().add("dia-hoy");
        }
        GridPane.setHalignment(cabecera, HPos.CENTER);
        return cabecera;
    }

    private static List<Actividad> delDia(List<Actividad> actividades, LocalDate dia) {
        return actividades.stream().filter(a -> a.getInicio().toLocalDate().equals(dia)).toList();
    }

    private static ColumnConstraints columnaFlexible() {
        ColumnConstraints c = new ColumnConstraints(60, 110, Double.MAX_VALUE);
        c.setHgrow(Priority.ALWAYS);
        return c;
    }

    private static double minutosDesdeInicio(LocalDateTime momento) {
        return ChronoUnit.MINUTES.between(momento.toLocalDate().atTime(HORA_INICIO, 0), momento);
    }

    private static double alto() { return (HORA_FIN - HORA_INICIO) * ALTO_HORA; }

    static LocalDate lunesDe(LocalDate fecha) { return fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)); }
}
