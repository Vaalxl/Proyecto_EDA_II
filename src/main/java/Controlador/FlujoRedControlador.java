package Controlador;

import Modelo.AppModelo;
import Modelo.FlujoRedModelo;
import Vista.FlujoRedVista;
import javafx.scene.Parent;

import java.util.List;

// Conecta la vista de Flujos de Red con el modelo y avanza camino por camino
public class FlujoRedControlador {

    private final FlujoRedVista vista;
    private FlujoRedModelo red;
    private List<FlujoRedModelo.Paso> pasos;
    private int indice;

    public FlujoRedControlador(AppModelo modelo, Navegador navegador) {
        this.vista = new FlujoRedVista(modelo);
        vista.getBtnRegresar().setOnAction(e -> navegador.mostrarMenu());
        vista.getBtnPaso().setOnAction(e -> siguientePaso());
        vista.getBtnTodo().setOnAction(e -> ejecutarTodo());
        vista.getBtnReiniciar().setOnAction(e -> reiniciar());
        vista.getCmbEjemplo().setOnAction(e -> reiniciar());
        vista.getCmbAlgoritmo().setOnAction(e -> reiniciar());
        reiniciar();
    }

    private void reiniciar() {
        red = vista.getCmbEjemplo().getValue();
        FlujoRedModelo.Algoritmo algoritmo = vista.getCmbAlgoritmo().getValue();
        pasos = red.resolver(algoritmo);
        indice = 0;

        int n = red.getCantidadNodos();
        vista.dibujarGrafo(red, new int[n][n], null);
        vista.limpiarPasos();
        vista.agregarPaso("Algoritmo: " + algoritmo);
        vista.agregarPaso("Fuente: " + red.getNombres()[red.getFuente()]
                + "   Sumidero: " + red.getNombres()[red.getSumidero()]);
        vista.setFlujo("Flujo total: 0");
        vista.setBotonesActivos(true);
    }

    private void siguientePaso() {
        if (indice < pasos.size()) {
            FlujoRedModelo.Paso paso = pasos.get(indice);
            indice++;
            vista.dibujarGrafo(red, paso.getFlujo(), paso.getCamino());
            vista.agregarPaso("Camino " + indice + ": " + textoCamino(paso.getCamino())
                    + "  | cuello de botella = " + paso.getCuelloBotella()
                    + "  | flujo = " + paso.getFlujoTotal());
            vista.setFlujo("Flujo total: " + paso.getFlujoTotal());
        }
        if (indice == pasos.size()) {
            terminar();
        }
    }

    private void ejecutarTodo() {
        while (indice < pasos.size()) {
            siguientePaso();
        }
    }

    private void terminar() {
        int maximo = pasos.isEmpty() ? 0 : pasos.get(pasos.size() - 1).getFlujoTotal();
        int n = red.getCantidadNodos();
        int[][] flujoFinal = pasos.isEmpty() ? new int[n][n] : pasos.get(pasos.size() - 1).getFlujo();
        vista.dibujarGrafo(red, flujoFinal, null);
        vista.agregarPaso("No hay más caminos aumentantes.");
        vista.agregarPaso("FLUJO MÁXIMO = " + maximo + " (en " + pasos.size() + " caminos)");
        vista.setFlujo("Flujo máximo: " + maximo);
        vista.setBotonesActivos(false);
    }

    private String textoCamino(List<Integer> camino) {
        StringBuilder sb = new StringBuilder();
        int[][] cap = red.getCapacidad();
        for (int i = 0; i < camino.size(); i++) {
            if (i > 0) {
                // Si la arista original va al revés, se está cancelando flujo (arista de retroceso)
                boolean retroceso = cap[camino.get(i - 1)][camino.get(i)] == 0;
                sb.append(retroceso ? " ⇠ " : " → ");
            }
            sb.append(red.getNombres()[camino.get(i)]);
        }
        return sb.toString();
    }

    public Parent getVista() { return vista.getRoot(); }
}