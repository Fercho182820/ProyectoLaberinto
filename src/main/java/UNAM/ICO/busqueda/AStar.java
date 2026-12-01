package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.Laberinto;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;

/**
 * Algoritmo A* (búsqueda informada). Ordena la cola por f = g + h, donde g es el costo ya
 * recorrido y h una estimación de lo que falta. Con una heurística admisible y consistente
 * entrega la misma ruta de costo mínimo que Dijkstra, explorando igual o menos celdas.
 */
public class AStar implements Buscador {

    /** Elemento de la cola: f = g + h. A igual f sale primero el de mayor g (más cerca de la meta). */
    private record Entrada(Celda celda, int f, int g, long secuencia) { }

    private static final int INFINITO = Integer.MAX_VALUE;

    private final Heuristica heuristica;

    /** A* con la distancia en línea recta como heurística. */
    public AStar() {
        this(new HeuristicaEuclidiana());
    }

    public AStar(Heuristica heuristica) {
        this.heuristica = Objects.requireNonNull(heuristica, "La heurística no puede ser null");
    }

    @Override
    public String nombre() {
        return "A* (" + heuristica.nombre() + ")";
    }

    @Override
    public Resultado buscar(Laberinto lab, Celda inicio, Celda fin) {
        Rutas.validar(lab, inicio, fin);
        long t0 = System.nanoTime();

        int filas = lab.filas();
        int cols = lab.columnas();
        int[][] g = new int[filas][cols];               // mejor costo conocido desde el inicio
        for (int[] fila : g) {
            Arrays.fill(fila, INFINITO);
        }
        boolean[][] cerrada = new boolean[filas][cols];
        Celda[][] padre = new Celda[filas][cols];
        List<Celda> orden = new ArrayList<>();

        PriorityQueue<Entrada> cola = new PriorityQueue<>(
                Comparator.comparingInt(Entrada::f)
                        .thenComparing(Comparator.comparingInt(Entrada::g).reversed())
                        .thenComparingLong(Entrada::secuencia));
        long secuencia = 0;

        g[inicio.fila()][inicio.col()] = 0;
        cola.add(new Entrada(inicio, heuristica.estimar(inicio, fin), 0, secuencia++));
        boolean encontrada = false;

        while (!cola.isEmpty()) {
            Celda actual = cola.poll().celda();
            if (cerrada[actual.fila()][actual.col()]) {
                continue;                               // entrada obsoleta
            }
            cerrada[actual.fila()][actual.col()] = true;
            orden.add(actual);                          // "explorada" = sacada de la cola y procesada
            if (actual.equals(fin)) {
                encontrada = true;
                break;
            }
            int gActual = g[actual.fila()][actual.col()];   // siempre finito
            for (Celda vecino : lab.vecinos(actual)) {
                if (cerrada[vecino.fila()][vecino.col()]) {
                    continue;                           // con heurística consistente nunca se reabre
                }
                int nuevoG = gActual + lab.costo(vecino.fila(), vecino.col());
                if (nuevoG < g[vecino.fila()][vecino.col()]) {
                    g[vecino.fila()][vecino.col()] = nuevoG;
                    padre[vecino.fila()][vecino.col()] = actual;
                    int f = nuevoG + heuristica.estimar(vecino, fin);
                    cola.add(new Entrada(vecino, f, nuevoG, secuencia++));
                }
            }
        }

        List<Celda> ruta = encontrada ? Rutas.reconstruir(padre, fin) : List.of();
        int costo = encontrada ? Rutas.costo(lab, ruta) : 0;
        if (encontrada && costo != g[fin.fila()][fin.col()]) {
            throw new IllegalStateException("Inconsistencia interna: costo de la ruta "
                    + costo + " distinto de g(meta) " + g[fin.fila()][fin.col()]);
        }
        long tiempo = System.nanoTime() - t0;
        return new Resultado(encontrada, ruta, costo, orden, tiempo, nombre());
    }
}
