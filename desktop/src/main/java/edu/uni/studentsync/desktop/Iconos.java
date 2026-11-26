package edu.uni.studentsync.desktop;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.SVGPath;

/**
 * Iconos de la interfaz dibujados con SVGPath (JavaFX puro, sin librerías ni imágenes).
 * Las vistas los usan con fx:factory, por ejemplo {@code <Iconos fx:factory="calendario"/>};
 * el color lo pone la hoja de estilos con la clase "icono".
 */
public final class Iconos {

    /** Tamaño en pantalla; los trazos se dibujan en una cuadrícula de 24 x 24. */
    private static final double TAMANO = 18;

    private Iconos() { }

    public static Node resumen()    { return icono("M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z"); }
    public static Node menu()       { return icono("M3 6h18v2H3zM3 11h18v2H3zM3 16h18v2H3z"); }
    public static Node calendario() {
        return icono("M7 2h2v2h6V2h2v2h1.5A2.5 2.5 0 0 1 21 6.5v12a2.5 2.5 0 0 1-2.5 2.5h-13A2.5 2.5 0 0 1 3 18.5v-12"
                + "A2.5 2.5 0 0 1 5.5 4H7zM5 9v9.5c0 .3.2.5.5.5h13c.3 0 .5-.2.5-.5V9z");
    }
    public static Node billetera() {
        return icono("M4 6.5A2.5 2.5 0 0 1 6.5 4H18v3h.5A2.5 2.5 0 0 1 21 9.5v8a2.5 2.5 0 0 1-2.5 2.5h-12"
                + "A2.5 2.5 0 0 1 4 17.5zM15 13.5a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0-3 0z");
    }
    public static Node enviar()     { return icono("M3 11.5 21 3l-7.5 18-2.7-6.8z"); }
    public static Node luna()       { return icono("M20.5 14.5A8.5 8.5 0 0 1 9.5 3.5a8.5 8.5 0 1 0 11 11z"); }
    public static Node sol() {
        return icono("M12 7a5 5 0 1 0 0 10 5 5 0 1 0 0-10z"
                + "M11 1h2v3h-2zM11 20h2v3h-2zM1 11h3v2H1zM20 11h3v2h-3z"
                + "M3.55 4.97 4.97 3.55 7.09 5.67 5.67 7.09z"
                + "M19.03 3.55l1.42 1.42-2.12 2.12-1.42-1.42z"
                + "M20.45 19.03l-1.42 1.42-2.12-2.12 1.42-1.42z"
                + "M4.97 20.45l-1.42-1.42 2.12-2.12 1.42 1.42z");
    }
    public static Node salir() {
        return icono("M10 3H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h4v-2H6V5h4zM16.6 7.4 15.2 8.8 17.4 11H9v2h8.4l-2.2 2.2 1.4 1.4L21.2 12z");
    }
    public static Node anterior()   { return icono("M15.4 7.4 14 6l-6 6 6 6 1.4-1.4-4.6-4.6z"); }
    public static Node siguiente()  { return icono("M8.6 7.4 10 6l6 6-6 6-1.4-1.4 4.6-4.6z"); }
    public static Node mas()        { return icono("M11 5h2v6h6v2h-6v6h-2v-6H5v-2h6z"); }
    public static Node eliminar() {
        return icono("M9 3h6l1 2h4v2H4V5h4zM6 9h12l-.9 11.1A2 2 0 0 1 15.1 22H8.9a2 2 0 0 1-2-1.9z");
    }
    public static Node ingreso()    { return icono("M12 4l7 7h-4.5v9h-5v-9H5z"); }
    public static Node gasto()      { return icono("M12 20l-7-7h4.5V4h5v9H19z"); }
    public static Node check()      { return icono("M9 16.2 4.8 12l-1.4 1.4L9 19 21 7l-1.4-1.4z"); }

    /** Crea el icono a partir de un trazo SVG de 24 x 24, escalado a TAMANO. */
    public static Node icono(String trazo) {
        SVGPath forma = new SVGPath();
        forma.setContent(trazo);
        forma.setFillRule(FillRule.EVEN_ODD); // los subtrazos internos quedan huecos (calendario, billetera)
        forma.getStyleClass().add("icono");
        forma.setScaleX(TAMANO / 24);
        forma.setScaleY(TAMANO / 24);
        return new Group(forma); // el Group mide el icono ya escalado
    }
}
