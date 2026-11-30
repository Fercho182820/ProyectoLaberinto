package UNAM.ICO.busqueda;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.modelo.Resultado;
import UNAM.ICO.representacion.Laberinto;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Búsqueda en anchura (no informada). Encuentra la ruta con MENOS PASOS,
 * pero ignora los costos de las celdas: sirve como línea base de comparación.
 */
public class BFS implements Buscador {

    @Override
    public String nombre() {
        return "BFS";
    }

    @Override
    public Resultado buscar(Laberinto lab, Celda inicio, Celda fin) {
        Rutas.validar(lab, inicio, fin);
        long t0 = System.nanoTime();

        boolean[][] visitada = new boolean[lab.filas()][lab.columnas()];
        Celda[][] padre = new Celda[lab.filas()][lab.columnas()];
        List<Celda> orden = new ArrayList<>();
        Deque<Celda> cola = new ArrayDeque<>();

        visitada[inicio.fila()][inicio.col()] = true;   // se marca al ENCOLAR, no al sacar
        cola.add(inicio);
        boolean encontrada = false;

        while (!cola.isEmpty()) {
            Celda actual = cola.poll();
            orden.add(actual);                          // "explorada" = sacada de la cola
            if (actual.equals(fin)) {
                encontrada = true;
                break;
            }
            for (Celda vecino : lab.vecinos(actual)) {
                if (!visitada[vecino.fila()][vecino.col()]) {
                    visitada[vecino.fila()][vecino.col()] = true;
                    padre[vecino.fila()][vecino.col()] = actual;
                    cola.add(vecino);
                }
            }
        }

        List<Celda> ruta = encontrada ? Rutas.reconstruir(padre, fin) : List.of();
        int costo = encontrada ? Rutas.costo(lab, ruta) : 0;
        long tiempo = System.nanoTime() - t0;
        return new Resultado(encontrada, ruta, costo, orden, tiempo, nombre());
    }
}
