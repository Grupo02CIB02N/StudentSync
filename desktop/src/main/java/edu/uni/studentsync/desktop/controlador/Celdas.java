package edu.uni.studentsync.desktop.controlador;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Callback;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Celdas de tabla reutilizables con el estilo de la app: insignias de color, montos con signo,
 * barras de progreso y categorías con un punto de color. El formato vive aquí; el color, en estilos.css.
 */
final class Celdas {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("EEE d MMM", Locale.of("es", "PE"));

    private Celdas() { }

    /** Muestra el texto como insignia; claseDe elige la variante (insignia-exito, insignia-error...). */
    static <T> Callback<TableColumn<T, String>, TableCell<T, String>> insignia(Function<String, String> claseDe) {
        return columna -> new TableCell<>() {
            @Override
            protected void updateItem(String texto, boolean vacia) {
                super.updateItem(texto, vacia);
                setText(null);
                if (vacia || texto == null || texto.isBlank()) {
                    setGraphic(null);
                    return;
                }
                setGraphic(insignia(texto, claseDe.apply(texto)));
            }
        };
    }

    /** Texto en negrita: la columna principal de la fila (descripción, acreedor...). */
    static <T> Callback<TableColumn<T, String>, TableCell<T, String>> titulo() {
        return columna -> new TableCell<>() {
            @Override
            protected void updateItem(String texto, boolean vacia) {
                super.updateItem(texto, vacia);
                setText(vacia ? null : texto);
                getStyleClass().remove("celda-titulo");
                getStyleClass().add("celda-titulo");
            }
        };
    }

    /** Monto con signo y color: verde si suma al balance, rojo si resta. */
    static <T> Callback<TableColumn<T, BigDecimal>, TableCell<T, BigDecimal>> montoConSigno() {
        return columna -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal monto, boolean vacia) {
                super.updateItem(monto, vacia);
                getStyleClass().removeAll("monto-ingreso", "monto-gasto");
                if (vacia || monto == null) {
                    setText(null);
                    return;
                }
                setText(montoConSigno(monto));
                getStyleClass().add(monto.signum() < 0 ? "monto-gasto" : "monto-ingreso");
            }
        };
    }

    /** Barra de progreso con su porcentaje; claseDe pone el color según el porcentaje. */
    static <T> Callback<TableColumn<T, Number>, TableCell<T, Number>> progreso(Function<Integer, String> claseDe) {
        return columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number porcentaje, boolean vacia) {
                super.updateItem(porcentaje, vacia);
                setText(null);
                if (vacia || porcentaje == null) {
                    setGraphic(null);
                    return;
                }
                ProgressBar barra = new ProgressBar(Math.min(1, porcentaje.intValue() / 100.0));
                barra.setPrefWidth(110);
                barra.getStyleClass().add(claseDe.apply(porcentaje.intValue()));
                HBox caja = new HBox(10, barra, new Label(porcentaje.intValue() + " %"));
                caja.setAlignment(Pos.CENTER_LEFT);
                setGraphic(caja);
            }
        };
    }

    /** Nombre de la categoría con un punto de color (siempre el mismo color para el mismo nombre). */
    static <T> Callback<TableColumn<T, String>, TableCell<T, String>> categoria() {
        return columna -> new TableCell<>() {
            @Override
            protected void updateItem(String nombre, boolean vacia) {
                super.updateItem(nombre, vacia);
                setText(null);
                if (vacia || nombre == null || nombre.isBlank()) {
                    setGraphic(null);
                    return;
                }
                HBox caja = new HBox(8, new Circle(4, Color.web(colorDe(nombre))), new Label(nombre));
                caja.setAlignment(Pos.CENTER_LEFT);
                setGraphic(caja);
            }
        };
    }

    /** Celda de lista que dibuja cada elemento con el nodo que devuelve dibujar. */
    static <T> Callback<ListView<T>, ListCell<T>> lista(Function<T, Node> dibujar) {
        return lista(dibujar, null);
    }

    /** Celda de lista con soporte opcional para doble clic primario sobre un elemento. */
    static <T> Callback<ListView<T>, ListCell<T>> lista(Function<T, Node> dibujar, Consumer<T> alDobleClic) {
        return vista -> {
            ListCell<T> celda = new ListCell<>() {
                {
                    setPrefWidth(0); // la celda se ajusta al ancho de la lista: sin barra horizontal
                }

                @Override
                protected void updateItem(T elemento, boolean vacia) {
                    super.updateItem(elemento, vacia);
                    setText(null);
                    if (vacia || elemento == null) {
                        setGraphic(null);
                        return;
                    }
                    Node nodo = dibujar.apply(elemento);
                    if (nodo instanceof Region fila) { // la fila ocupa todo el ancho (montos alineados a la derecha)
                        fila.setMinWidth(0);
                        fila.prefWidthProperty().bind(widthProperty().subtract(16));
                    }
                    setGraphic(nodo);
                }
            };
            if (alDobleClic != null) {
                celda.setOnMouseClicked(e -> {
                    if (e.getClickCount() == 2 && e.getButton() == MouseButton.PRIMARY && !celda.isEmpty()) {
                        alDobleClic.accept(celda.getItem());
                    }
                });
            }
            return celda;
        };
    }

    /** Etiqueta con estilo de insignia, para usarla fuera de una tabla. */
    static Label insignia(String texto, String variante) {
        Label insignia = new Label(texto);
        insignia.getStyleClass().addAll("insignia", variante);
        insignia.setMinWidth(Region.USE_PREF_SIZE); // una insignia nunca se corta con "..."
        return insignia;
    }

    /** "+ S/ 350.00" o "− S/ 28.00". */
    static String montoConSigno(BigDecimal monto) {
        return (monto.signum() < 0 ? "− S/ " : "+ S/ ") + monto.abs().setScale(2);
    }

    /** Color del uso de un presupuesto: verde, ámbar desde el 80 % y rojo al pasar el 100 %. */
    static String claseUso(int porcentaje) {
        return porcentaje > 100 ? "uso-excedido" : porcentaje >= 80 ? "uso-alerta" : "uso-ok";
    }

    /** Fecha corta y legible: "Lun 10 nov". */
    static String fecha(LocalDate fecha) {
        String texto = fecha.format(FECHA).replace(".", "");
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    /** Cuánto falta para una fecha: "Hoy", "Mañana", "En 5 días" o "Hace 2 días". */
    static String faltan(LocalDate fecha, LocalDate hoy) {
        long dias = ChronoUnit.DAYS.between(hoy, fecha);
        return dias == 0 ? "Hoy" : dias == 1 ? "Mañana" : dias > 1 ? "En " + dias + " días"
                : dias == -1 ? "Ayer" : "Hace " + (-dias) + " días";
    }

    /** Color de la paleta de Horarios según el nombre, para que una categoría tenga siempre el mismo. */
    static String colorDe(String nombre) {
        return ColoresActividad.PALETA[Math.floorMod(nombre.trim().toLowerCase(Locale.ROOT).hashCode(),
                ColoresActividad.PALETA.length)];
    }
}
