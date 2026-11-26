package edu.uni.studentsync.desktop.controlador;

import edu.uni.studentsync.desktop.Iconos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.shape.SVGPath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas unitarias del menú lateral desplegable y el botón dinámico de tema. */
class PrincipalControllerTest {

    @Test
    void textoBotonTemaIndicaElTemaContrarioAlActual() {
        assertEquals("Tema oscuro", PrincipalController.textoBotonTema(false));
        assertEquals("Tema claro", PrincipalController.textoBotonTema(true));
    }

    @Test
    void anchoBarraCambiaEntreContraidaYExpandida() {
        assertTrue(PrincipalController.anchoBarra(false) < PrincipalController.anchoBarra(true));
        assertEquals(64, PrincipalController.anchoBarra(false));
        assertEquals(230, PrincipalController.anchoBarra(true));
    }

    @Test
    void iconosDeTemaYMenuSonValidosYUsanEstiloIcono() {
        Node luna = Iconos.luna();
        Node sol = Iconos.sol();
        Node menu = Iconos.menu();

        Group gLuna = assertInstanceOf(Group.class, luna);
        Group gSol = assertInstanceOf(Group.class, sol);
        Group gMenu = assertInstanceOf(Group.class, menu);
        SVGPath pLuna = assertInstanceOf(SVGPath.class, gLuna.getChildren().getFirst());
        SVGPath pSol = assertInstanceOf(SVGPath.class, gSol.getChildren().getFirst());
        SVGPath pMenu = assertInstanceOf(SVGPath.class, gMenu.getChildren().getFirst());

        assertTrue(pLuna.getStyleClass().contains("icono"));
        assertTrue(pSol.getStyleClass().contains("icono"));
        assertTrue(pMenu.getStyleClass().contains("icono"));
        assertNotEquals(pLuna.getContent(), pSol.getContent());
    }
}
