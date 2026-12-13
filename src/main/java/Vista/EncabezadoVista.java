package Vista;

import Modelo.AppModelo;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

// Encabezado azul (logo, institución, materia, estudiante y botón Regresar) que usan las pantallas de cada tema
public final class EncabezadoVista {

    private EncabezadoVista() { }

    public static VBox crear(AppModelo modelo, Button btnRegresar) {
        Label lblInst = new Label(modelo.getInstitucion());
        lblInst.getStyleClass().add("header-titulo");
        Label lblMat = new Label(modelo.getMateria());
        lblMat.getStyleClass().add("header-subtitulo");
        Label lblNom = new Label(modelo.getEstudiante());
        lblNom.getStyleClass().add("header-nombre");
        VBox textos = new VBox(3, lblInst, lblMat, lblNom);
        textos.setAlignment(Pos.CENTER_LEFT);

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        btnRegresar.getStyleClass().add("boton-borde");

        HBox banda = new HBox(18, DecoracionVista.logo(70), textos, espacio, btnRegresar);
        banda.setAlignment(Pos.CENTER_LEFT);
        banda.setPadding(new Insets(12, 28, 12, 28));
        banda.getStyleClass().add("header-azul");

        return new VBox(
                DecoracionVista.franja("franja-roja-media"),
                banda,
                DecoracionVista.franja("franja-blanca"),
                DecoracionVista.franja("franja-roja-media"));
    }
}