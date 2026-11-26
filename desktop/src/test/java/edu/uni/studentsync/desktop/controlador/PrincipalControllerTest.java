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

/** Pruebas unitarias del botón dinámico de tema (texto e icono sol/luna). */
class PrincipalControllerTest {

    @Test
    void textoBotonTemaIndicaElTemaContrarioAlActual() {
        assertEquals("Tema oscuro", PrincipalController.textoBotonTema(false));
        assertEquals("Tema claro", PrincipalController.textoBotonTema(true));
    }

    @Test
    void iconosDeTemaSonDistintosYUsanEstiloIcono() {
        Node luna = Iconos.luna();
        Node sol = Iconos.sol();

        Group gLuna = assertInstanceOf(Group.class, luna);
        Group gSol = assertInstanceOf(Group.class, sol);
        SVGPath pLuna = assertInstanceOf(SVGPath.class, gLuna.getChildren().getFirst());
        SVGPath pSol = assertInstanceOf(SVGPath.class, gSol.getChildren().getFirst());

        assertTrue(pLuna.getStyleClass().contains("icono"));
        assertTrue(pSol.getStyleClass().contains("icono"));
        assertNotEquals(pLuna.getContent(), pSol.getContent());
    }
}
