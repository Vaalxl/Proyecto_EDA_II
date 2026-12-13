package Modelo;

// Calcula Fibonacci de dos formas y cuenta las operaciones para comparar su eficiencia
public class FibonacciModelo {
    public record Resultado(long valor, long operaciones, long tiempoNs) { }
    public static final int N_MAXIMO = 35;
    public static final String CODIGO_RECURSIVO =
            "long fib(int n) {\n" +
            "    if (n <= 1) return n;\n" +
            "    return fib(n - 1) + fib(n - 2);\n" +
            "}";

    public static final String CODIGO_ITERATIVO =
            "long fib(int n) {\n" +
            "    long a = 0, b = 1;\n" +
            "    for (int i = 0; i < n; i++) {\n" +
            "        long c = a + b;\n" +
            "        a = b;\n" +
            "        b = c;\n" +
            "    }\n" +
            "    return a;\n" +
            "}";

    private long llamadas;


    public Resultado recursivo(int n) {
        llamadas = 0;
        long inicio = System.nanoTime();
        long valor = fibRecursivo(n);
        long tiempo = System.nanoTime() - inicio;
        return new Resultado(valor, llamadas, tiempo);
    }

    private long fibRecursivo(int n) {
        llamadas++;
        if (n <= 1) {
            return n;
        }
        return fibRecursivo(n - 1) + fibRecursivo(n - 2);
    }

  
    public Resultado iterativo(int n) {
        long operaciones = 0;
        long inicio = System.nanoTime();
        long a = 0, b = 1;
        for (int i = 0; i < n; i++) {
            long c = a + b;
            a = b;
            b = c;
            operaciones++;
        }
        long tiempo = System.nanoTime() - inicio;
        return new Resultado(a, operaciones, tiempo);
    }
}