package Modelo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// Red de flujo con matriz de capacidades y los algoritmos Ford-Fulkerson (DFS) y Edmonds-Karp (BFS)
public class FlujoRedModelo {

    public enum Algoritmo {
        FORD_FULKERSON("Ford-Fulkerson (DFS)"),
        EDMONDS_KARP("Edmonds-Karp (BFS)");

        private final String nombre;
        Algoritmo(String nombre) { this.nombre = nombre; }

        @Override
        public String toString() { return nombre; }
    }

    // Un paso = un camino aumentante encontrado
    public static class Paso {
        private final List<Integer> camino;
        private final int cuelloBotella;
        private final int flujoTotal;
        private final int[][] flujo;

        public Paso(List<Integer> camino, int cuelloBotella, int flujoTotal, int[][] flujo) {
            this.camino = camino;
            this.cuelloBotella = cuelloBotella;
            this.flujoTotal = flujoTotal;
            this.flujo = flujo;
        }

        public List<Integer> getCamino() { return camino; }
        public int getCuelloBotella() { return cuelloBotella; }
        public int getFlujoTotal() { return flujoTotal; }
        public int[][] getFlujo() { return flujo; }
    }

    private final String nombreEjemplo;
    private final String[] nombres;
    private final int[][] capacidad;
    private final double[][] posiciones;
    private final int fuente;
    private final int sumidero;

    public FlujoRedModelo(String nombreEjemplo, String[] nombres, double[][] posiciones,
                          int fuente, int sumidero) {
        this.nombreEjemplo = nombreEjemplo;
        this.nombres = nombres;
        this.posiciones = posiciones;
        this.fuente = fuente;
        this.sumidero = sumidero;
        this.capacidad = new int[nombres.length][nombres.length];
    }

    public void agregarArista(int u, int v, int cap) {
        capacidad[u][v] = cap;
    }

    // ----------------- Ejemplos -----------------

    public static List<FlujoRedModelo> ejemplos() {
        // Ejemplo 1: red pequeña (flujo máximo = 19)
        FlujoRedModelo e1 = new FlujoRedModelo("Ejemplo 1 (6 nodos)",
                new String[]{"S", "A", "B", "C", "D", "T"},
                new double[][]{{60, 170}, {220, 60}, {420, 60}, {220, 280}, {420, 280}, {580, 170}},
                0, 5);
        e1.agregarArista(0, 1, 10);
        e1.agregarArista(0, 3, 10);
        e1.agregarArista(1, 2, 4);
        e1.agregarArista(1, 3, 2);
        e1.agregarArista(1, 4, 8);
        e1.agregarArista(3, 4, 9);
        e1.agregarArista(4, 2, 6);
        e1.agregarArista(2, 5, 10);
        e1.agregarArista(4, 5, 10);

        // Ejemplo 2: red clásica del libro de Cormen (flujo máximo = 23)
        FlujoRedModelo e2 = new FlujoRedModelo("Ejemplo 2 (Cormen)",
                new String[]{"s", "v1", "v2", "v3", "v4", "t"},
                new double[][]{{60, 170}, {220, 60}, {220, 280}, {420, 60}, {420, 280}, {580, 170}},
                0, 5);
        e2.agregarArista(0, 1, 16);
        e2.agregarArista(0, 2, 13);
        e2.agregarArista(2, 1, 4);
        e2.agregarArista(1, 3, 12);
        e2.agregarArista(3, 2, 9);
        e2.agregarArista(2, 4, 14);
        e2.agregarArista(4, 3, 7);
        e2.agregarArista(3, 5, 20);
        e2.agregarArista(4, 5, 4);

        return List.of(e1, e2);
    }

    // ----------------- Algoritmos -----------------

    // Ejecuta el algoritmo y devuelve cada camino aumentante encontrado
    public List<Paso> resolver(Algoritmo algoritmo) {
        int n = nombres.length;
        int[][] flujo = new int[n][n];
        int flujoTotal = 0;
        List<Paso> pasos = new ArrayList<>();

        while (true) {
            int[] padre = (algoritmo == Algoritmo.EDMONDS_KARP)
                    ? buscarBFS(flujo)
                    : buscarDFS(flujo);
            if (padre[sumidero] == -1) {
                break; // ya no hay caminos aumentantes
            }

            // Reconstruir el camino y calcular el cuello de botella
            List<Integer> camino = new ArrayList<>();
            int cuello = Integer.MAX_VALUE;
            for (int v = sumidero; v != fuente; v = padre[v]) {
                int u = padre[v];
                cuello = Math.min(cuello, residual(flujo, u, v));
                camino.add(v);
            }
            camino.add(fuente);
            Collections.reverse(camino);

            // Aumentar el flujo a lo largo del camino
            for (int i = 0; i < camino.size() - 1; i++) {
                int u = camino.get(i);
                int v = camino.get(i + 1);
                flujo[u][v] += cuello;
                flujo[v][u] -= cuello;
            }
            flujoTotal += cuello;
            pasos.add(new Paso(camino, cuello, flujoTotal, copiar(flujo)));
        }
        return pasos;
    }

    // Capacidad residual de u a v
    private int residual(int[][] flujo, int u, int v) {
        return capacidad[u][v] - flujo[u][v];
    }

    // Edmonds-Karp: busca el camino más corto (en número de aristas) con BFS
    private int[] buscarBFS(int[][] flujo) {
        int n = nombres.length;
        int[] padre = new int[n];
        Arrays.fill(padre, -1);
        boolean[] visitado = new boolean[n];
        ArrayDeque<Integer> cola = new ArrayDeque<>();
        cola.add(fuente);
        visitado[fuente] = true;
        while (!cola.isEmpty()) {
            int u = cola.poll();
            for (int v = 0; v < n; v++) {
                if (!visitado[v] && residual(flujo, u, v) > 0) {
                    visitado[v] = true;
                    padre[v] = u;
                    cola.add(v);
                }
            }
        }
        return padre;
    }

    // Ford-Fulkerson: busca cualquier camino con DFS
    private int[] buscarDFS(int[][] flujo) {
        int n = nombres.length;
        int[] padre = new int[n];
        Arrays.fill(padre, -1);
        boolean[] visitado = new boolean[n];
        dfs(fuente, flujo, visitado, padre);
        return padre;
    }

    private boolean dfs(int u, int[][] flujo, boolean[] visitado, int[] padre) {
        visitado[u] = true;
        if (u == sumidero) {
            return true;
        }
        for (int v = 0; v < nombres.length; v++) {
            if (!visitado[v] && residual(flujo, u, v) > 0) {
                padre[v] = u;
                if (dfs(v, flujo, visitado, padre)) {
                    return true;
                }
            }
        }
        return false;
    }

    private int[][] copiar(int[][] m) {
        int[][] c = new int[m.length][];
        for (int i = 0; i < m.length; i++) {
            c[i] = m[i].clone();
        }
        return c;
    }

    // ----------------- Getters -----------------

    public String[] getNombres() { return nombres; }
    public int[][] getCapacidad() { return capacidad; }
    public double[][] getPosiciones() { return posiciones; }
    public int getFuente() { return fuente; }
    public int getSumidero() { return sumidero; }
    public int getCantidadNodos() { return nombres.length; }

    @Override
    public String toString() { return nombreEjemplo; }
}