package Vista;

import Modelo.AppModelo;
import Modelo.FlujoRedModelo;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.List;

// Pantalla del tema 5: Ford-Fulkerson y Edmonds-Karp con el grafo dibujado
public class FlujoRedVista {

    private static final double RADIO = 22;
    private static final Color AZUL = Color.web("#0B2357");
    private static final Color ROJO = Color.web("#E5361B");
    private static final Color NARANJA = Color.web("#F2B132");
    private static final Color GRIS = Color.web("#8A94AD");

    private final BorderPane root = new BorderPane();
    private final Button btnRegresar = new Button("← Regresar");
    private final Button btnPaso = new Button("Siguiente camino");
    private final Button btnTodo = new Button("Ejecutar todo");
    private final Button btnReiniciar = new Button("Reiniciar");
    private final ComboBox<FlujoRedModelo> cmbEjemplo = new ComboBox<>();
    private final ComboBox<FlujoRedModelo.Algoritmo> cmbAlgoritmo = new ComboBox<>();
    private final Pane lienzo = new Pane();
    private final Label lblFlujo = new Label("Flujo total: 0");
    private final ListView<String> lstPasos = new ListView<>();

    public FlujoRedVista(AppModelo modelo) {
        root.setTop(EncabezadoVista.crear(modelo, btnRegresar));
        root.setBottom(DecoracionVista.pie());

        Label titulo = new Label("5. Flujos de Red: Ford-Fulkerson y Edmonds-Karp");
        titulo.getStyleClass().add("tema-titulo");

        Label explicacion = new Label(
                "Problema del flujo máximo: ¿cuánto puede pasar como máximo desde la fuente hasta el "
                + "sumidero sin superar la capacidad de cada arista? Ambos algoritmos buscan caminos "
                + "aumentantes en la red residual y suman su cuello de botella hasta que ya no exista "
                + "ningún camino. Ford-Fulkerson busca el camino con DFS, O(E · f) donde f es el flujo "
                + "máximo; Edmonds-Karp lo busca con BFS (camino más corto), O(V · E²).");
        explicacion.getStyleClass().add("tema-texto");
        explicacion.setWrapText(true);

        // Controles
        cmbEjemplo.getItems().addAll(FlujoRedModelo.ejemplos());
        cmbEjemplo.getSelectionModel().selectFirst();
        cmbAlgoritmo.getItems().addAll(FlujoRedModelo.Algoritmo.values());
        cmbAlgoritmo.getSelectionModel().selectFirst();
        btnPaso.getStyleClass().add("boton-azul");
        btnTodo.getStyleClass().add("boton-azul");
        btnReiniciar.getStyleClass().add("boton-gris");
        HBox controles = new HBox(10, cmbEjemplo, cmbAlgoritmo, btnPaso, btnTodo, btnReiniciar);
        controles.setAlignment(Pos.CENTER_LEFT);

        // Grafo + lista de pasos
        lienzo.setPrefSize(640, 340);
        lienzo.setMinSize(640, 340);
        lienzo.getStyleClass().add("lienzo-grafo");

        lblFlujo.getStyleClass().add("flujo-maximo");
        lstPasos.setPrefWidth(320);
        VBox.setVgrow(lstPasos, Priority.ALWAYS);
        Label lblLeyenda = new Label("Rojo: camino aumentante actual\nNaranja: arista usada en retroceso\nEtiqueta: flujo / capacidad");
        lblLeyenda.getStyleClass().add("leyenda");
        VBox panelDerecho = new VBox(10, lblFlujo, lstPasos, lblLeyenda);
        HBox.setHgrow(panelDerecho, Priority.ALWAYS);

        HBox zona = new HBox(16, lienzo, panelDerecho);

        VBox contenido = new VBox(14, titulo, DecoracionVista.ornamento(90), explicacion, controles, zona);
        contenido.getStyleClass().add("tarjeta");
        contenido.setPadding(new Insets(20, 30, 24, 30));

        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-tema");
        root.setCenter(scroll);
    }

    // Dibuja la red: flujo = matriz de flujos actual, camino = nodos del camino a resaltar (puede ser null)
    public void dibujarGrafo(FlujoRedModelo red, int[][] flujo, List<Integer> camino) {
        lienzo.getChildren().clear();
        int[][] cap = red.getCapacidad();
        double[][] pos = red.getPosiciones();
        int n = red.getCantidadNodos();

        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                if (cap[u][v] > 0) {
                    Color color = GRIS;
                    if (camino != null) {
                        if (usaArista(camino, u, v)) {
                            color = ROJO;      // se usa hacia adelante
                        } else if (usaArista(camino, v, u)) {
                            color = NARANJA;   // se usa en retroceso (se cancela flujo)
                        }
                    }
                    dibujarArista(pos[u], pos[v], Math.max(0, flujo[u][v]) + " / " + cap[u][v], color);
                }
            }
        }

        for (int i = 0; i < n; i++) {
            Color relleno = (i == red.getFuente() || i == red.getSumidero()) ? ROJO : AZUL;
            Circle c = new Circle(pos[i][0], pos[i][1], RADIO, relleno);
            c.setStroke(Color.WHITE);
            c.setStrokeWidth(3);
            Text t = new Text(red.getNombres()[i]);
            t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
            t.setFill(Color.WHITE);
            t.setX(pos[i][0] - t.getLayoutBounds().getWidth() / 2);
            t.setY(pos[i][1] + 5);
            lienzo.getChildren().addAll(c, t);
        }
    }

    private boolean usaArista(List<Integer> camino, int u, int v) {
        for (int i = 0; i < camino.size() - 1; i++) {
            if (camino.get(i) == u && camino.get(i + 1) == v) {
                return true;
            }
        }
        return false;
    }

    private void dibujarArista(double[] a, double[] b, String etiqueta, Color color) {
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double largo = Math.hypot(dx, dy);
        double ux = dx / largo;
        double uy = dy / largo;

        double x1 = a[0] + ux * RADIO;
        double y1 = a[1] + uy * RADIO;
        double x2 = b[0] - ux * RADIO;
        double y2 = b[1] - uy * RADIO;

        Line linea = new Line(x1, y1, x2, y2);
        linea.setStroke(color);
        linea.setStrokeWidth(color == GRIS ? 2 : 4);

        // Punta de flecha
        double tam = 12;
        Polygon flecha = new Polygon(
                x2, y2,
                x2 - ux * tam - uy * tam / 2, y2 - uy * tam + ux * tam / 2,
                x2 - ux * tam + uy * tam / 2, y2 - uy * tam - ux * tam / 2);
        flecha.setFill(color);

        Label lbl = new Label(etiqueta);
        lbl.getStyleClass().add("etiqueta-arista");
        lbl.setLayoutX((a[0] + b[0]) / 2 - 22 - uy * 14);
        lbl.setLayoutY((a[1] + b[1]) / 2 - 11 + ux * 14);

        lienzo.getChildren().addAll(linea, flecha, lbl);
    }

    // ----------------- Métodos que usa el controlador -----------------

    public void setFlujo(String texto) { lblFlujo.setText(texto); }
    public void agregarPaso(String texto) {
        lstPasos.getItems().add(texto);
        lstPasos.scrollTo(lstPasos.getItems().size() - 1);
    }
    public void limpiarPasos() { lstPasos.getItems().clear(); }
    public void setBotonesActivos(boolean activos) {
        btnPaso.setDisable(!activos);
        btnTodo.setDisable(!activos);
    }

    public Parent getRoot() { return root; }
    public Button getBtnRegresar() { return btnRegresar; }
    public Button getBtnPaso() { return btnPaso; }
    public Button getBtnTodo() { return btnTodo; }
    public Button getBtnReiniciar() { return btnReiniciar; }
    public ComboBox<FlujoRedModelo> getCmbEjemplo() { return cmbEjemplo; }
    public ComboBox<FlujoRedModelo.Algoritmo> getCmbAlgoritmo() { return cmbAlgoritmo; }
}