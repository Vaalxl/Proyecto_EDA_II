package Controlador;

import Modelo.AppModelo;
import Modelo.FibonacciModelo;
import Vista.EficienciaVista;
import javafx.scene.Parent;

// Conecta la vista de Eficiencia Algorítmica con el modelo de Fibonacci
public class EficienciaControlador {

    private final EficienciaVista vista;
    private final FibonacciModelo fibonacci = new FibonacciModelo();

    public EficienciaControlador(AppModelo modelo, Navegador navegador) {
        this.vista = new EficienciaVista(modelo);
        vista.getBtnRegresar().setOnAction(e -> navegador.mostrarMenu());
        vista.getBtnComparar().setOnAction(e -> comparar());
        comparar(); // muestra resultados iniciales con n = 20
    }

    private void comparar() {
        int n = vista.getValorN();

        FibonacciModelo.Resultado rec = fibonacci.recursivo(n);
        FibonacciModelo.Resultado ite = fibonacci.iterativo(n);
        vista.mostrarRecursivo(n, rec);
        vista.mostrarIterativo(n, ite);

        long veces = rec.operaciones() / Math.max(1, ite.operaciones());
        vista.mostrarConclusion("Conclusión: con n = " + n + ", el recursivo hizo "
                + String.format("%,d", rec.operaciones()) + " llamadas y el iterativo solo "
                + ite.operaciones() + " iteraciones, es decir, unas " + String.format("%,d", veces)
                + " veces más trabajo. El recursivo repite los mismos cálculos muchas veces, por eso "
                + "crece de forma exponencial; el iterativo calcula cada valor una sola vez.");

        // Gráfico de 1 a n
        vista.limpiarGrafico();
        for (int i = 1; i <= n; i++) {
            vista.agregarPuntoGrafico(i,
                    fibonacci.recursivo(i).operaciones(),
                    fibonacci.iterativo(i).operaciones());
        }
    }

    public Parent getVista() { return vista.getRoot(); }
}
