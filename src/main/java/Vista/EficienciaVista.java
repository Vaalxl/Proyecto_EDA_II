package Vista;

import Modelo.AppModelo;
import Modelo.FibonacciModelo;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// Pantalla del tema 1: compara Fibonacci recursivo O(2^n) vs iterativo O(n)
public class EficienciaVista {

    private final BorderPane root = new BorderPane();
    private final Button btnRegresar = new Button("← Regresar");
    private final Button btnComparar = new Button("Comparar");
    private final Spinner<Integer> spinnerN = new Spinner<>(1, FibonacciModelo.N_MAXIMO, 20);

    private final Label lblRecResultado = new Label();
    private final Label lblRecOperaciones = new Label();
    private final Label lblRecTiempo = new Label();
    private final Label lblIteResultado = new Label();
    private final Label lblIteOperaciones = new Label();
    private final Label lblIteTiempo = new Label();
    private final Label lblConclusion = new Label();

    private final XYChart.Series<Number, Number> serieRecursiva = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> serieIterativa = new XYChart.Series<>();

    public EficienciaVista(AppModelo modelo) {
        root.setTop(EncabezadoVista.crear(modelo, btnRegresar));
        root.setBottom(DecoracionVista.pie());

        Label titulo = new Label("1. Eficiencia Algorítmica: Fibonacci");
        titulo.getStyleClass().add("tema-titulo");

        Label explicacion = new Label(
                "La eficiencia algorítmica mide cuántos recursos (tiempo y operaciones) necesita un "
                + "algoritmo según el tamaño de la entrada n. Aquí resolvemos el mismo problema, el "
                + "n-ésimo número de Fibonacci, con dos algoritmos y comparamos cuántas operaciones hace cada uno.");
        explicacion.getStyleClass().add("tema-texto");
        explicacion.setWrapText(true);

        // Controles
        spinnerN.setEditable(true);
        spinnerN.setPrefWidth(90);
        btnComparar.getStyleClass().add("boton-azul");
        Label lblN = new Label("Valor de n (1 a " + FibonacciModelo.N_MAXIMO + "):");
        lblN.getStyleClass().add("tema-negrita");
        HBox controles = new HBox(12, lblN, spinnerN, btnComparar);
        controles.setAlignment(Pos.CENTER_LEFT);

        // Tarjetas de cada algoritmo
        VBox tarjetaRec = crearTarjeta("Fibonacci recursivo", "Complejidad: O(2ⁿ) – exponencial",
                FibonacciModelo.CODIGO_RECURSIVO, lblRecResultado, lblRecOperaciones, lblRecTiempo);
        VBox tarjetaIte = crearTarjeta("Fibonacci iterativo", "Complejidad: O(n) – lineal",
                FibonacciModelo.CODIGO_ITERATIVO, lblIteResultado, lblIteOperaciones, lblIteTiempo);
        HBox.setHgrow(tarjetaRec, Priority.ALWAYS);
        HBox.setHgrow(tarjetaIte, Priority.ALWAYS);
        HBox tarjetas = new HBox(16, tarjetaRec, tarjetaIte);

        // Gráfico de operaciones vs n
        NumberAxis ejeX = new NumberAxis();
        ejeX.setLabel("n");
        NumberAxis ejeY = new NumberAxis();
        ejeY.setLabel("Operaciones");
        LineChart<Number, Number> grafico = new LineChart<>(ejeX, ejeY);
        grafico.setTitle("Crecimiento de operaciones según n");
        grafico.setCreateSymbols(true);
        grafico.setPrefHeight(320);
        serieRecursiva.setName("Recursivo O(2ⁿ)");
        serieIterativa.setName("Iterativo O(n)");
        grafico.getData().add(serieRecursiva);
        grafico.getData().add(serieIterativa);

        lblConclusion.getStyleClass().add("conclusion");
        lblConclusion.setWrapText(true);
        lblConclusion.setMaxWidth(Double.MAX_VALUE);

        VBox contenido = new VBox(16, titulo, DecoracionVista.ornamento(90), explicacion,
                controles, tarjetas, lblConclusion, grafico);
        contenido.getStyleClass().add("tarjeta");
        contenido.setPadding(new Insets(20, 30, 24, 30));

        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-tema");
        root.setCenter(scroll);
    }

    private VBox crearTarjeta(String nombre, String complejidad, String codigo,
                              Label lblResultado, Label lblOperaciones, Label lblTiempo) {
        Label lblNombre = new Label(nombre);
        lblNombre.getStyleClass().add("algoritmo-titulo");
        Label lblComplejidad = new Label(complejidad);
        lblComplejidad.getStyleClass().add("algoritmo-complejidad");

        TextArea txtCodigo = new TextArea(codigo);
        txtCodigo.setEditable(false);
        txtCodigo.getStyleClass().add("codigo");
        txtCodigo.setPrefRowCount(9);

        for (Label l : new Label[]{lblResultado, lblOperaciones, lblTiempo}) {
            l.getStyleClass().add("resultado");
        }

        VBox tarjeta = new VBox(8, lblNombre, lblComplejidad, txtCodigo,
                lblResultado, lblOperaciones, lblTiempo);
        tarjeta.getStyleClass().add("tarjeta-algoritmo");
        tarjeta.setMaxWidth(Double.MAX_VALUE);
        return tarjeta;
    }

    // ----------------- Métodos que usa el controlador -----------------

    public int getValorN() {
        // Toma lo que el usuario escribió en el spinner y lo limita al rango permitido
        try {
            int n = Integer.parseInt(spinnerN.getEditor().getText().trim());
            n = Math.max(1, Math.min(FibonacciModelo.N_MAXIMO, n));
            spinnerN.getValueFactory().setValue(n);
            return n;
        } catch (NumberFormatException ex) {
            spinnerN.getEditor().setText(String.valueOf(spinnerN.getValue()));
            return spinnerN.getValue();
        }
    }

    public void mostrarRecursivo(int n, FibonacciModelo.Resultado r) {
        lblRecResultado.setText("fib(" + n + ") = " + r.valor());
        lblRecOperaciones.setText("Llamadas recursivas: " + String.format("%,d", r.operaciones()));
        lblRecTiempo.setText("Tiempo: " + String.format("%.3f", r.tiempoNs() / 1_000_000.0) + " ms");
    }

    public void mostrarIterativo(int n, FibonacciModelo.Resultado r) {
        lblIteResultado.setText("fib(" + n + ") = " + r.valor());
        lblIteOperaciones.setText("Iteraciones del ciclo: " + String.format("%,d", r.operaciones()));
        lblIteTiempo.setText("Tiempo: " + String.format("%.3f", r.tiempoNs() / 1_000_000.0) + " ms");
    }

    public void mostrarConclusion(String texto) {
        lblConclusion.setText(texto);
    }

    public void limpiarGrafico() {
        serieRecursiva.getData().clear();
        serieIterativa.getData().clear();
    }

    public void agregarPuntoGrafico(int n, long opsRecursivo, long opsIterativo) {
        serieRecursiva.getData().add(new XYChart.Data<>(n, opsRecursivo));
        serieIterativa.getData().add(new XYChart.Data<>(n, opsIterativo));
    }

    public Parent getRoot() { return root; }
    public Button getBtnRegresar() { return btnRegresar; }
    public Button getBtnComparar() { return btnComparar; }
}