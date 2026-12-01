package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.Laberinto;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Algoritmo de Dijkstra (búsqueda no informada de costo uniforme).
 * Siempre expande la celda con menor costo acumulado desde el inicio,
 * por lo que la primera vez que saca la meta ya conoce la ruta de costo mínimo.
 * Requiere costos positivos (el proyecto usa de 1 a 9).
 */
public class Dijkstra implements Buscador {

    /** Elemento de la cola de prioridad. La secuencia desempata: mismo costo, sale primero el más antiguo. */
    private record Entrada(Celda celda, int costo, long secuencia) { }

    private static final int INFINITO = Integer.MAX_VALUE;

    @Override
    public String nombre() {
        return "Dijkstra";
    }

    @Override
    public Resultado buscar(Laberinto lab, Celda inicio, Celda fin) {
        Rutas.validar(lab, inicio, fin);
        long t0 = System.nanoTime();

        int filas = lab.filas();
        int cols = lab.columnas();
        int[][] dist = new int[filas][cols];            // mejor costo conocido desde el inicio
        for (int[] fila : dist) {
            Arrays.fill(fila, INFINITO);
        }
        boolean[][] cerrada = new boolean[filas][cols]; // celdas ya procesadas (su costo es definitivo)
        Celda[][] padre = new Celda[filas][cols];
        List<Celda> orden = new ArrayList<>();

        PriorityQueue<Entrada> cola = new PriorityQueue<>(
                Comparator.comparingInt(Entrada::costo).thenComparingLong(Entrada::secuencia));
        long secuencia = 0;

        dist[inicio.fila()][inicio.col()] = 0;
        cola.add(new Entrada(inicio, 0, secuencia++));
        boolean encontrada = false;

        while (!cola.isEmpty()) {
            Celda actual = cola.poll().celda();
            if (cerrada[actual.fila()][actual.col()]) {
                continue;                               // entrada obsoleta: ya se procesó con un costo menor
            }
            cerrada[actual.fila()][actual.col()] = true;
            orden.add(actual);                          // "explorada" = sacada de la cola y procesada
            if (actual.equals(fin)) {
                encontrada = true;
                break;
            }
            int costoActual = dist[actual.fila()][actual.col()];   // siempre finito: nunca se encola infinito
            for (Celda vecino : lab.vecinos(actual)) {
                if (cerrada[vecino.fila()][vecino.col()]) {
                    continue;
                }
                int nuevo = costoActual + lab.costo(vecino.fila(), vecino.col());
                if (nuevo < dist[vecino.fila()][vecino.col()]) {   // relajación: encontramos un camino más barato
                    dist[vecino.fila()][vecino.col()] = nuevo;
                    padre[vecino.fila()][vecino.col()] = actual;
                    cola.add(new Entrada(vecino, nuevo, secuencia++));
                }
            }
        }

        List<Celda> ruta = encontrada ? Rutas.reconstruir(padre, fin) : List.of();
        int costo = encontrada ? Rutas.costo(lab, ruta) : 0;
        if (encontrada && costo != dist[fin.fila()][fin.col()]) {
            throw new IllegalStateException("Inconsistencia interna: costo de la ruta "
                    + costo + " distinto de la distancia calculada " + dist[fin.fila()][fin.col()]);
        }
        long tiempo = System.nanoTime() - t0;
        return new Resultado(encontrada, ruta, costo, orden, tiempo, nombre());
    }
}
