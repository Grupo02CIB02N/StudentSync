package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.datos.ActividadDAO;
import edu.uni.studentsync.datos.CategoriaDAO;
import edu.uni.studentsync.desktop.MainApp;
import edu.uni.studentsync.desktop.Sesion;
import edu.uni.studentsync.modelo.Actividad;
import edu.uni.studentsync.modelo.Categoria;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;

import java.io.IOException;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Controlador de Horarios.fxml: vista semanal de actividades (HU-03, HU-04). */
public class HorariosController {

    private static final int HORA_INICIO = 6;
    private static final int HORA_FIN = 24;
    private static final double ALTO_HORA = 44;
    private static final String COLOR_POR_DEFECTO = "#4A6FA5";
    private static final Locale ES = Locale.of("es", "PE");
    private static final String[] DIAS = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private Label lblSemana;
    @FXML private ScrollPane scroll;
    @FXML private GridPane gridSemana;

    private final Map<Integer, String> colores = new HashMap<>();
    private LocalDate lunes = lunesDe(LocalDate.now());

    @FXML
    private void initialize() {
        gridSemana.getColumnConstraints().add(new ColumnConstraints(48));
        for (int i = 0; i < 7; i++) {
            ColumnConstraints c = new ColumnConstraints(90, 120, Double.MAX_VALUE);
            c.setHgrow(Priority.ALWAYS);
            gridSemana.getColumnConstraints().add(c);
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

    @FXML private void onHoy()             { lunes = lunesDe(LocalDate.now()); cargar(); }
    @FXML private void onSemanaAnterior()  { lunes = lunes.minusWeeks(1); cargar(); }
    @FXML private void onSemanaSiguiente() { lunes = lunes.plusWeeks(1); cargar(); }

    @FXML
    private void onNuevaActividad() {
        LocalDate hoy = LocalDate.now();
        LocalDate fecha = hoy.isBefore(lunes) || hoy.isAfter(lunes.plusDays(6)) ? lunes : hoy;
        try {
            ActividadFormController form = MainApp.abrirDialogo(gridSemana.getScene().getWindow(), "ActividadForm.fxml",
                    "Nueva actividad", (ActividadFormController f) -> f.preparar(fecha));
            if (form.isGuardado()) {
                cargar();
            }
        } catch (IOException ex) {
            error("No se pudo abrir el formulario.", ex);
        }
    }

    /** Vuelve a dibujar la semana con las actividades del usuario. */
    private void cargar() {
        LocalDate domingo = lunes.plusDays(6);
        lblSemana.setText(lunes.getDayOfMonth() + " – " + domingo.format(DateTimeFormatter.ofPattern("d MMM yyyy", ES)));
        int idUsuario = Sesion.getUsuario().getIdUsuario();
        try {
            colores.clear();
            new CategoriaDAO().listar(idUsuario, Categoria.Ambito.Actividad).forEach(c -> colores.put(c.getIdCategoria(), c.getColor()));
            List<Actividad> actividades = new ActividadDAO().listarEntre(idUsuario, lunes.atStartOfDay(), lunes.plusDays(7).atStartOfDay());
            dibujarSemana(actividades);
        } catch (SQLException ex) {
            error("No se pudieron cargar las actividades.", ex);
        }
    }

    private void dibujarSemana(List<Actividad> actividades) {
        gridSemana.getChildren().clear();
        gridSemana.add(columnaHoras(), 0, 1);
        LocalDate hoy = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            LocalDate dia = lunes.plusDays(i);
            Label cabecera = new Label(DIAS[i] + " " + dia.getDayOfMonth());
            cabecera.getStyleClass().add("dia-cabecera");
            if (dia.equals(hoy)) {
                cabecera.getStyleClass().add("dia-hoy");
            }
            GridPane.setHalignment(cabecera, HPos.CENTER);
            gridSemana.add(cabecera, i + 1, 0);
            gridSemana.add(columnaDia(dia, actividades, dia.equals(hoy)), i + 1, 1);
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

    /** Columna de un día: líneas de cada hora y un bloque por actividad, en carriles si se cruzan. */
    private Pane columnaDia(LocalDate dia, List<Actividad> actividades, boolean esHoy) {
        Pane columna = new Pane();
        columna.setPrefHeight(alto());
        columna.getStyleClass().add("columna-dia");
        if (esHoy) {
            columna.getStyleClass().add("columna-dia-hoy");
        }
        for (int h = 0; h < HORA_FIN - HORA_INICIO; h++) {
            Line linea = new Line(0, h * ALTO_HORA, 0, h * ALTO_HORA);
            linea.endXProperty().bind(columna.widthProperty());
            linea.getStyleClass().add("linea-hora");
            columna.getChildren().add(linea);
        }
        List<Actividad> delDia = actividades.stream().filter(a -> a.getInicio().toLocalDate().equals(dia)).toList();
        List<Integer> carriles = asignarCarriles(delDia);
        int totalCarriles = carriles.stream().mapToInt(c -> c + 1).max().orElse(1);
        for (int i = 0; i < delDia.size(); i++) {
            columna.getChildren().add(bloque(delDia.get(i), columna, carriles.get(i), totalCarriles));
        }
        return columna;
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

    private VBox bloque(Actividad a, Pane columna, int carril, int totalCarriles) {
        double desde = Math.max(0, minutosDesdeInicio(a.getInicio()));
        double hasta = Math.min((HORA_FIN - HORA_INICIO) * 60.0, minutosDesdeInicio(a.getFin()));
        Label titulo = new Label(a.getTitulo());
        titulo.getStyleClass().add("bloque-titulo");
        Label horas = new Label(a.getInicio().format(FORMATO_HORA) + "–" + a.getFin().format(FORMATO_HORA));
        VBox bloque = new VBox(titulo, horas);
        bloque.getStyleClass().add("bloque-actividad");
        // el color viene de la BD, validado por el CHECK de Categoria (#RRGGBB)
        bloque.setStyle("-fx-background-color: " + colores.getOrDefault(a.getIdCategoria(), COLOR_POR_DEFECTO) + ";");
        bloque.setLayoutY(desde * ALTO_HORA / 60);
        bloque.setPrefHeight(Math.max(18, (hasta - desde) * ALTO_HORA / 60 - 2));
        bloque.prefWidthProperty().bind(columna.widthProperty().divide(totalCarriles).subtract(4));
        bloque.layoutXProperty().bind(columna.widthProperty().divide(totalCarriles).multiply(carril).add(2));
        Tooltip.install(bloque, new Tooltip(a.resumen() + (a.esRecurrente() ? "\n(se repite)" : "")));
        return bloque;
    }

    private static double minutosDesdeInicio(LocalDateTime momento) {
        return ChronoUnit.MINUTES.between(momento.toLocalDate().atTime(HORA_INICIO, 0), momento);
    }

    private static double alto() { return (HORA_FIN - HORA_INICIO) * ALTO_HORA; }

    private static LocalDate lunesDe(LocalDate fecha) { return fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)); }

    private void error(String mensaje, Exception ex) {
        ex.printStackTrace(); // el detalle va a la consola, no a la pantalla
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}
