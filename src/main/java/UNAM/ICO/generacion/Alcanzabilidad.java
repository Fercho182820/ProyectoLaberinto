package UNAM.ICO.generacion;

import UNAM.ICO.modelo.Celda;
import UNAM.ICO.representacion.Laberinto;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Utilidad propia de generacion/ para comprobar conectividad con un BFS simple,
 * sin depender del paquete busqueda/. Solo usa la interfaz {@link Laberinto},
 * así que funciona con cualquier representación.
 */
public final class Alcanzabilidad {

    private Alcanzabilidad() {
    }

    /** Cuántas celdas transitables se pueden alcanzar desde 'origen' (incluida ella). */
    public static int contarAlcanzables(Laberinto lab, Celda origen) {
        return recorrer(lab, origen, null);
    }

    public static boolean hayCamino(Laberinto lab, Celda origen, Celda destino) {
        return recorrer(lab, origen, destino) < 0;
    }

    /** Devuelve -1 si encontró 'destino'; si no, la cantidad de celdas visitadas. */
    private static int recorrer(Laberinto lab, Celda origen, Celda destino) {
        if (!lab.esTransitable(origen.fila(), origen.col())) {
            return 0;
        }
        boolean[][] visitada = new boolean[lab.filas()][lab.columnas()];
        Deque<Celda> cola = new ArrayDeque<>();
        cola.add(origen);
        visitada[origen.fila()][origen.col()] = true;
        int visitadas = 0;
        while (!cola.isEmpty()) {
            Celda actual = cola.poll();
            visitadas++;
            if (actual.equals(destino)) {
                return -1;
            }
            for (Celda vecino : lab.vecinos(actual)) {
                if (!visitada[vecino.fila()][vecino.col()]) {
                    visitada[vecino.fila()][vecino.col()] = true;
                    cola.add(vecino);
                }
            }
        }
        return visitadas;
    }
}
